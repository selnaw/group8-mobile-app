package com.group8.campusspace.ui.heatmap

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.group8.campusspace.ui.style.CampusGlassBackground
import com.group8.campusspace.ui.style.rememberGlassStyle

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
    val style = rememberGlassStyle()
    val selectedBuilding = state.buildings.firstOrNull {
        it.buildingId == state.selectedBuildingId
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CampusGlassBackground(style)

        Scaffold(containerColor = Color.Transparent) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                HeatmapHeader(
                    title = selectedBuilding?.buildingName
                        ?: stringResource(R.string.heatmap_title),
                    showBack = selectedBuilding != null,
                    onBack = viewModel::backToBuildings,
                    onRefresh = viewModel::refresh
                )

                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = viewModel::refresh,
                    modifier = Modifier.fillMaxSize()
                ) {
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
}

/** 和首页同款头部：透明底 + 玻璃圆钮，进门后左边多一枚返回键。 */
@Composable
private fun HeatmapHeader(
    title: String,
    showBack: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit
) {
    val style = rememberGlassStyle()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBack) {
            GlassIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
        } else {
            Spacer(Modifier.width(4.dp))
        }

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = style.title
        )

        GlassIconButton(
            icon = Icons.Outlined.Refresh,
            contentDescription = stringResource(R.string.refresh),
            onClick = onRefresh
        )
    }
}

@Composable
private fun GlassIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val style = rememberGlassStyle()
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(style.glassFill, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = style.iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun BuildingOverview(
    state: HeatmapUiState,
    onBuildingClick: (String) -> Unit
) {
    val style = rememberGlassStyle()

    if (state.buildings.isEmpty()) {
        EmptyState(message = stringResource(R.string.empty_title))
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(
                    R.string.last_updated_format,
                    state.lastUpdated?.formatHm() ?: "--:--"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = style.subtitle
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
    val style = rememberGlassStyle()

    Column(modifier = Modifier.fillMaxSize()) {
        if (state.floors.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.floors.forEach { floor ->
                    FloorTab(
                        text = stringResource(R.string.floor_format, floor),
                        selected = floor == state.selectedFloor,
                        onClick = { onFloorSelect(floor) }
                    )
                }
            }
            Spacer(Modifier.size(12.dp))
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
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 16.dp),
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
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )
        Spacer(Modifier.size(2.dp))
        Text(
            text = stringResource(
                R.string.last_updated_format,
                state.lastUpdated?.formatHm() ?: "--:--"
            ),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = style.subtitle
        )
    }
}

/** 楼层切换：和首页时间档同一种胶囊语言，深色下也能看清选中态。 */
@Composable
private fun FloorTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val style = rememberGlassStyle()
    val shape = CircleShape

    Box(
        modifier = Modifier
            .background(
                brush = if (selected) style.filterSelectedBrush else SolidColor(style.filterFill),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 9.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) style.filterSelectedText else style.filterText
        )
    }
}

