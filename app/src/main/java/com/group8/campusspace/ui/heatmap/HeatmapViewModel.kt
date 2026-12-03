package com.group8.campusspace.ui.heatmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.model.BuildingOccupancy
import com.group8.campusspace.domain.model.RoomAvailability
import com.group8.campusspace.domain.usecase.GetBuildingOccupancyUseCase
import com.group8.campusspace.domain.usecase.GetRoomAvailabilityUseCase
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HeatmapUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val buildings: List<BuildingOccupancy> = emptyList(),
    val selectedBuildingId: String? = null,
    val floors: List<Int> = emptyList(),
    val selectedFloor: Int = 1,
    val rooms: List<RoomAvailability> = emptyList(),
    val lastUpdated: Instant? = null
)

class HeatmapViewModel(
    private val repository: RoomRepository,
    private val getBuildingOccupancy: GetBuildingOccupancyUseCase,
    private val getRoomAvailability: GetRoomAvailabilityUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HeatmapUiState())
    val uiState: StateFlow<HeatmapUiState> = _uiState.asStateFlow()

    init {
        loadBuildings()
        startAutoRefresh()
    }

    /** 下拉刷新或顶部刷新按钮：保留已有内容，不显示整页骨架。 */
    fun refresh() {
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val buildings = getBuildingOccupancy()
                _uiState.update {
                    it.copy(
                        buildings = buildings,
                        lastUpdated = buildings.firstOrNull()?.lastUpdated
                    )
                }
                val buildingId = _uiState.value.selectedBuildingId
                if (buildingId != null) {
                    val rooms = getRoomAvailability(
                        buildingId = buildingId,
                        floor = _uiState.value.selectedFloor
                    )
                    _uiState.update { it.copy(rooms = rooms) }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                if (_uiState.value.buildings.isEmpty()) {
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "加载失败")
                    }
                }
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun selectBuilding(buildingId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedBuildingId = buildingId,
                    isLoading = true,
                    errorMessage = null
                )
            }
            runCatching {
                repository.getClassrooms()
                    .filter { it.buildingId == buildingId }
                    .map { it.floor }
                    .distinct()
                    .sorted()
            }.onSuccess { floors ->
                val firstFloor = floors.firstOrNull() ?: 1
                _uiState.update { it.copy(floors = floors, selectedFloor = firstFloor) }
                loadRooms(buildingId, firstFloor)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = error.message ?: "加载失败")
                }
            }
        }
    }

    fun selectFloor(floor: Int) {
        val buildingId = _uiState.value.selectedBuildingId ?: return
        _uiState.update { it.copy(selectedFloor = floor) }
        loadRooms(buildingId, floor)
    }

    fun backToBuildings() {
        _uiState.update {
            it.copy(
                selectedBuildingId = null,
                floors = emptyList(),
                rooms = emptyList(),
                errorMessage = null,
                isLoading = false
            )
        }
    }

    private fun loadBuildings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getBuildingOccupancy() }
                .onSuccess { buildings ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            buildings = buildings,
                            lastUpdated = buildings.firstOrNull()?.lastUpdated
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

    private fun loadRooms(buildingId: String, floor: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getRoomAvailability(buildingId, floor) }
                .onSuccess { rooms ->
                    _uiState.update { it.copy(isLoading = false, rooms = rooms) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "加载失败")
                    }
                }
        }
    }

    /** 每分钟静默刷新，保证空闲率与当前时间一致，不打断用户操作。 */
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
            val buildings = runCatching { getBuildingOccupancy() }
                .getOrNull() ?: return@launch
            _uiState.update {
                it.copy(
                    buildings = buildings,
                    lastUpdated = buildings.firstOrNull()?.lastUpdated
                )
            }

            val buildingId = _uiState.value.selectedBuildingId ?: return@launch
            val rooms = runCatching {
                getRoomAvailability(buildingId, _uiState.value.selectedFloor)
            }.getOrNull() ?: return@launch
            _uiState.update { it.copy(rooms = rooms) }
        }
    }

    companion object {
        private const val AUTO_REFRESH_MILLIS = 60_000L

        fun factory(repository: RoomRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    HeatmapViewModel(
                        repository = repository,
                        getBuildingOccupancy = GetBuildingOccupancyUseCase(repository),
                        getRoomAvailability = GetRoomAvailabilityUseCase(repository)
                    )
                }
            }
    }
}
