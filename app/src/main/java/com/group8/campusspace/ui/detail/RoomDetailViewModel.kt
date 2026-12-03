package com.group8.campusspace.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.model.RoomDetail
import com.group8.campusspace.domain.time.ClassSlots
import com.group8.campusspace.domain.usecase.GetRoomDetailUseCase
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoomDetailUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val detail: RoomDetail? = null,
    val isFreeNow: Boolean = false
)

class RoomDetailViewModel(
    private val roomId: String,
    private val getRoomDetail: GetRoomDetailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoomDetailUiState())
    val uiState: StateFlow<RoomDetailUiState> = _uiState.asStateFlow()

    init {
        load()
        startAutoRefresh()
    }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getRoomDetail(roomId) }
                .onSuccess { detail ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detail = detail,
                            isFreeNow = detail?.let(::computeIsFreeNow) ?: false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "加载失败")
                    }
                }
        }
    }

    /** 每分钟静默刷新状态，跨节次时无需用户重新进入页面。 */
    private fun startAutoRefresh() {
        viewModelScope.launch {
            while (true) {
                delay(AUTO_REFRESH_MILLIS)
                silentRefresh()
            }
        }
    }

    private fun silentRefresh() {
        viewModelScope.launch {
            val detail = runCatching { getRoomDetail(roomId) }
                .getOrNull() ?: return@launch
            _uiState.update {
                it.copy(
                    detail = detail,
                    isFreeNow = computeIsFreeNow(detail)
                )
            }
        }
    }

    private fun computeIsFreeNow(detail: RoomDetail): Boolean {
        val now = LocalTime.now()
        val dayOfWeek = LocalDate.now().dayOfWeek.value
        return detail.sessions.none { ClassSlots.isActive(it, dayOfWeek, now) }
    }

    companion object {
        private const val AUTO_REFRESH_MILLIS = 60_000L

        fun factory(
            roomId: String,
            repository: RoomRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RoomDetailViewModel(
                    roomId = roomId,
                    getRoomDetail = GetRoomDetailUseCase(repository)
                )
            }
        }
    }
}
