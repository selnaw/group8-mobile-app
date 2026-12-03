package com.group8.campusspace.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.group8.campusspace.domain.model.RoomFilters
import com.group8.campusspace.domain.model.TimeRange
import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.time.ClassSlots
import com.group8.campusspace.domain.usecase.GetFreeRoomsUseCase
import com.group8.campusspace.ui.common.formatHm
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getFreeRooms: GetFreeRoomsUseCase,
    private val repository: RoomRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    // 筛选档位存进 SavedStateHandle：从详情页返回、甚至进程被回收重建，都还停在原来那一档
    private val _uiState = MutableStateFlow(
        HomeUiState(filter = savedFilter())
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // P0 阶段收藏还没接 D 的 DataStore，先用内存集合顶着；界面上暂不暴露入口
    private val favoriteRoomIds = mutableSetOf<String>()

    init {
        load(showSkeleton = true)
        // 60 秒轮询：页面一直开着也会自己跨过下课点，不用杀进程重进
        viewModelScope.launch {
            while (isActive) {
                delay(POLL_INTERVAL_MS)
                load(showSkeleton = false)
            }
        }
    }

    fun selectFilter(filter: TimeFilter) {
        if (_uiState.value.filter == filter) return
        savedStateHandle[KEY_FILTER] = filter.name
        _uiState.update { it.copy(filter = filter) }
        load(showSkeleton = false)
    }

    /** 上一次选过的档位；读不出来就退回「现在」。 */
    private fun savedFilter(): TimeFilter {
        val name = savedStateHandle.get<String>(KEY_FILTER) ?: return TimeFilter.NOW
        return runCatching { TimeFilter.valueOf(name) }.getOrDefault(TimeFilter.NOW)
    }

    fun toggleFavoriteOnly() {
        _uiState.update { it.copy(favoriteOnly = !it.favoriteOnly) }
        load(showSkeleton = false)
    }

    fun retry() = load(showSkeleton = true)

    /** 下拉刷新：不改骨架，只转刷新圈。 */
    fun refresh() {
        if (_uiState.value.isRefreshing) return
        load(showSkeleton = false, manual = true)
    }

    private fun load(showSkeleton: Boolean, manual: Boolean = false) {
        viewModelScope.launch {
            val skeleton = showSkeleton || _uiState.value.rooms.isEmpty()
            _uiState.update {
                it.copy(isLoading = skeleton, isRefreshing = manual, errorMessage = null)
            }
            val now = LocalTime.now()
            val state = _uiState.value

            // 闭馆时间之外没有「空教室」可言，直接给空结果，不调 UseCase
            if (now < ClassSlots.dayStart || now >= ClassSlots.dayEnd) {
                if (skeleton) delay(300)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isClosed = true,
                        rooms = emptyList(),
                        insufficientRooms = emptyList(),
                        rangeLabel = null,
                        lastUpdated = runCatching { repository.getLastUpdated() }.getOrNull()
                            ?: it.lastUpdated
                    )
                }
                return@launch
            }

            try {
                val range = state.filter.toRange(now)
                val rangeLabel = if (state.filter == TimeFilter.NOW) {
                    now.formatHm()
                } else {
                    "${range.start.formatHm()} – ${range.end.formatHm()}"
                }
                val rooms = getFreeRooms(
                    range = range,
                    filters = RoomFilters(
                        onlyFavorite = state.favoriteOnly,
                        favoriteRoomIds = favoriteRoomIds
                    ),
                    now = now
                )
                // 选了「1 小时 / 2 小时」时，把「现在空着但撑不满这个时段」的教室单独捞出来，
                // 否则用户切档位只能看到列表变短，看不出差别在哪。
                val insufficientRooms = if (state.filter == TimeFilter.NOW) {
                    emptyList()
                } else {
                    val nowRange = TimeRange(now, minOf(now.plusMinutes(1), ClassSlots.dayEnd))
                    val roomsFreeNow = getFreeRooms(
                        range = nowRange,
                        filters = RoomFilters(
                            onlyFavorite = state.favoriteOnly,
                            favoriteRoomIds = favoriteRoomIds
                        ),
                        now = now
                    )
                    val satisfiedIds = rooms.map { it.roomId }.toSet()
                    roomsFreeNow.filterNot { it.roomId in satisfiedIds }
                }
                val updated = runCatching { repository.getLastUpdated() }.getOrNull()
                val dayOfWeek = LocalDate.now().dayOfWeek.value
                val sessions = runCatching { repository.getSessionsForDay(dayOfWeek) }
                    .getOrDefault(emptyList())
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isClosed = false,
                        rooms = rooms,
                        insufficientRooms = insufficientRooms,
                        rangeLabel = rangeLabel,
                        queryWindow = if (state.filter == TimeFilter.NOW) null else range,
                        nowAtLoad = now,
                        sessionsByRoom = sessions.groupBy { session -> session.classroomId },
                        lastUpdated = updated ?: it.lastUpdated
                    )
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = error.message ?: "加载失败"
                    )
                }
            }
        }
    }

    companion object {
        private const val POLL_INTERVAL_MS = 60_000L
        private const val KEY_FILTER = "home_time_filter"

        fun factory(repository: RoomRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    getFreeRooms = GetFreeRoomsUseCase(repository),
                    repository = repository,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}

/**
 * 「现在」= 当前这一刻；「1 小时 / 2 小时」= 从此刻起的连续区间。
 * 结束时间必须截到闭馆时间 22:30，否则 A 的 isContinuousFree 会判定越界、整页无结果。
 */
private fun TimeFilter.toRange(now: LocalTime): TimeRange {
    val end = minOf(
        when (this) {
            TimeFilter.NOW -> now.plusMinutes(1)
            TimeFilter.ONE_HOUR -> now.plusHours(1)
            TimeFilter.TWO_HOURS -> now.plusHours(2)
        },
        ClassSlots.dayEnd
    )
    return TimeRange(start = now, end = end)
}


