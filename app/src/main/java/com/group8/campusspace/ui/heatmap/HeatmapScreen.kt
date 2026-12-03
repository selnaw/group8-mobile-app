package com.group8.campusspace.ui.heatmap

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group8.campusspace.R
import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.ui.common.formatHm
import com.group8.campusspace.ui.components.BuildingListSkeleton
import com.group8.campusspace.ui.components.EmptyState
import com.group8.campusspace.ui.components.ErrorState
import com.group8.campusspace.ui.components.RoomGridSkeleton
import com.group8.campusspace.ui.heatmap.components.BuildingOccupancyCard
import com.group8.campusspace.ui.heatmap.components.HeatmapLegend
import com.group8.campusspace.ui.heatmap.components.RoomGridCell

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeatmapScreen(
    repository: RoomRepository,
    onRoomClick: (String) -> Unit,
    viewModel: HeatmapViewModel = viewModel(
        factory = HeatmapViewModel.factory(repository)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedBuilding = state.buildings.firstOrNull {
        it.buildingId == state.selectedBuildingId
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selectedBuilding?.buildingName
                            ?: stringResource(R.string.heatmap_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    if (selectedBuilding != null) {
                        IconButton(onClick = viewModel::backToBuildings) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading && state.buildings.isEmpty() -> BuildingListSkeleton()
                    state.errorMessage != null -> ErrorState(
                        message = state.errorMessage.orEmpty(),
                        onRetry = viewModel::refresh
                    )
                    selectedBuilding == null -> BuildingOverview(
                        state = state,
                        onBuildingClick = viewModel::selectBuilding
                    )
                    else -> FloorView(
                        state = state,
                        onFloorSelect = viewModel::selectFloor,
                        onRoomClick = onRoomClick
                    )
                }
            }
        }
    }
}

@Composable
private fun BuildingOverview(
    state: HeatmapUiState,
    onBuildingClick: (String) -> Unit
) {
    if (state.buildings.isEmpty()) {
        EmptyState(message = stringResource(R.string.empty_title))
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(
                    R.string.last_updated_format,
                    state.lastUpdated?.formatHm() ?: "--:--"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item { HeatmapLegend() }
        items(state.buildings, key = { it.buildingId }) { building ->
            BuildingOccupancyCard(
                building = building,
                onClick = { onBuildingClick(building.buildingId) }
            )
        }
    }
}

@Composable
private fun FloorView(
    state: HeatmapUiState,
    onFloorSelect: (Int) -> Unit,
    onRoomClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (state.floors.size > 1) {
            PrimaryTabRow(
                selectedTabIndex = state.floors
                    .indexOf(state.selectedFloor)
                    .coerceAtLeast(0)
            ) {
                state.floors.forEach { floor ->
                    Tab(
                        selected = floor == state.selectedFloor,
                        onClick = { onFloorSelect(floor) },
                        text = { Text(stringResource(R.string.floor_format, floor)) }
                    )
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            // 手机 2 列、大屏平板 3 列、超宽屏 4 列
            val columnCount = when {
                maxWidth >= 840.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }
            when {
                state.isLoading -> RoomGridSkeleton()
                state.rooms.isEmpty() -> EmptyState(
                    message = stringResource(R.string.empty_rooms),
                    modifier = Modifier.fillMaxSize()
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(columnCount),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    gridItems(state.rooms, key = { it.room.id }) { room ->
                        RoomGridCell(
                            availability = room,
                            onClick = { onRoomClick(room.room.id) }
                        )
                    }
                }
            }
        }

        HeatmapLegend(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}
