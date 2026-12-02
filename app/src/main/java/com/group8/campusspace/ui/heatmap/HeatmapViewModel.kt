package com.group8.campusspace.ui.heatmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.group8.campusspace.data.repository.RoomRepository
import com.group8.campusspace.domain.model.BuildingOccupancy
import com.group8.campusspace.domain.model.RoomAvailability
import com.group8.campusspace.domain.usecase.GetBuildingOccupancyUseCase
import com.group8.campusspace.domain.usecase.GetRoomAvailabilityUseCase
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HeatmapUiState(
    val isLoading: Boolean = true,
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
    }

    fun refresh() {
        loadBuildings(reloadRooms = _uiState.value.selectedBuildingId != null)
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

    private fun loadBuildings(reloadRooms: Boolean = false) {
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
                    if (reloadRooms) {
                        val buildingId = _uiState.value.selectedBuildingId
                        if (buildingId != null) {
                            loadRooms(buildingId, _uiState.value.selectedFloor)
                        }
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

    companion object {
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
