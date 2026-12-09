package com.group8.campusspace.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group8.campusspace.R
import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.ui.components.ErrorState
import com.group8.campusspace.ui.components.SkeletonBox
import com.group8.campusspace.ui.home.components.RoomCardItem
import com.group8.campusspace.ui.home.components.TimeFilterRow
import com.group8.campusspace.ui.style.CampusGlassBackground
import com.group8.campusspace.ui.style.rememberGlassStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: RoomRepository,
    onRoomClick: (String) -> Unit = {},
    onOpenHeatmap: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(repository))
) {
    val state by viewModel.uiState.collectAsState()
    val style = rememberGlassStyle()

    Box(modifier = Modifier.fillMaxSize()) {
        CampusGlassBackground(style)

        Scaffold(containerColor = Color.Transparent) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                HomeHeader(
                    isLoading = state.isLoading,
                    isClosed = state.isClosed,
                    roomCount = state.rooms.size,
                    rangeText = state.rangeLabel,
                    selectedFilter = state.filter,
                    onSelectFilter = viewModel::selectFilter,
                    onOpenHeatmap = onOpenHeatmap
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    PullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = viewModel::refresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        when {
                            state.isLoading -> HomeSkeletonList()

                            state.errorMessage != null -> ScrollableContent {
                                ErrorState(
                                    message = stringResource(R.string.home_error_message),
                                    onRetry = viewModel::retry
                                )
                            }

                            state.rooms.isEmpty() -> ScrollableContent {
                                HomeEmptyState(
                                    isClosed = state.isClosed,
                                    onSeeOneHour = { viewModel.selectFilter(TimeFilter.ONE_HOUR) }
                                )
                            }

                            else -> {
                                // 用 saveable 的列表状态：从详情页返回后滚到哪儿就还在哪儿
                                val listState = rememberSaveable(saver = LazyListState.Saver) {
                                    LazyListState()
                                }
                                var lastFilter by rememberSaveable { mutableStateOf(state.filter.name) }
                                // 只有真正换档位时才回到顶部；返回重进不应该打断浏览位置
                                LaunchedEffect(state.filter) {
                                    if (state.filter.name != lastFilter) {
                                        lastFilter = state.filter.name
                                        if (state.rooms.isNotEmpty()) listState.scrollToItem(0)
                                    }
                                }
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 20.dp,
                                        end = 20.dp,
                                        top = 4.dp,
                                        bottom = 104.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(state.rooms, key = { it.roomId }) { room ->
                                        RoomCardItem(
                                            room = room,
                                            sessions = state.sessionsByRoom[room.roomId].orEmpty(),
                                            window = state.queryWindow,
                                            now = if (state.filter == TimeFilter.NOW) state.nowAtLoad else null,
                                            modifier = Modifier
                                                .animateItem()
                                                .clickable { onRoomClick(room.roomId) }
                                        )
                                    }

                                    if (state.insufficientRooms.isNotEmpty()) {
                                        item(key = "insufficient_header") {
                                            Text(
                                                text = stringResource(
                                                    R.string.home_insufficient_format,
                                                    state.insufficientRooms.size,
                                                    stringResource(state.filter.labelRes)
                                                ),
                                                modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = style.subtitle
                                            )
                                        }
                                        items(
                                            state.insufficientRooms,
                                            key = { "insufficient-${it.roomId}" }
                                        ) { room ->
                                            RoomCardItem(
                                                room = room,
                                                sessions = state.sessionsByRoom[room.roomId].orEmpty(),
                                                window = state.queryWindow,
                                                now = if (state.filter == TimeFilter.NOW) state.nowAtLoad else null,
                                                modifier = Modifier
                                                    .animateItem()
                                                    .alpha(0.55f)
                                                    .clickable { onRoomClick(room.roomId) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 悬浮图例：告诉用户灰块和蓝带分别是什么意思，不用去猜
                    if (!state.isLoading && state.rooms.isNotEmpty()) {
                        TimelineLegend(
                            selectedFilter = state.filter,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 20.dp)
                        )
                    }
                }
            }
        }
    }
}

/** 顶部标题区：大标题 + 一句真实统计，右侧热力图入口是一枚玻璃圆钮。 */
@Composable
private fun HomeHeader(
    isLoading: Boolean,
    isClosed: Boolean,
    roomCount: Int,
    rangeText: String?,
    selectedFilter: TimeFilter,
    onSelectFilter: (TimeFilter) -> Unit,
    onOpenHeatmap: () -> Unit
) {
    val style = rememberGlassStyle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 20.dp, top = 12.dp, bottom = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = style.title
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when {
                        isLoading -> stringResource(R.string.home_subtitle_loading)
                        isClosed -> stringResource(R.string.home_subtitle_closed)
                        selectedFilter == TimeFilter.ONE_HOUR -> stringResource(
                            R.string.home_result_one_hour_format,
                            rangeText ?: "--",
                            roomCount
                        )
                        selectedFilter == TimeFilter.TWO_HOURS -> stringResource(
                            R.string.home_result_two_hours_format,
                            rangeText ?: "--",
                            roomCount
                        )
                        else -> stringResource(
                            R.string.home_result_now_format,
                            rangeText ?: "--",
                            roomCount
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = style.subtitle
                )
            }

            Surface(
                shape = CircleShape,
                color = style.glassFill,
                border = BorderStroke(1.dp, style.glassBorder),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onOpenHeatmap)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.GridView,
                        contentDescription = stringResource(R.string.home_heatmap_entry),
                        tint = style.iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        TimeFilterRow(
            selected = selectedFilter,
            onSelect = onSelectFilter
        )
    }
}

/** 底部悬浮图例：渐变带 = 选中区间，灰块 = 有课，浅条 = 空闲。 */
@Composable
private fun TimelineLegend(
    selectedFilter: TimeFilter,
    modifier: Modifier = Modifier
) {
    val style = rememberGlassStyle()
    val swatch = RoundedCornerShape(5.dp)

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = style.legendFill,
        border = BorderStroke(1.dp, style.glassBorder),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(
                swatchModifier = Modifier
                    .size(width = 18.dp, height = 10.dp)
                    .background(style.highlightBrush, swatch),
                text = stringResource(
                    R.string.home_legend_selected_format,
                    stringResource(selectedFilter.labelRes)
                ),
                color = style.legendText
            )
            LegendItem(
                swatchModifier = Modifier
                    .size(width = 14.dp, height = 10.dp)
                    .background(style.busy, swatch),
                text = stringResource(R.string.home_legend_busy),
                color = style.legendText
            )
            LegendItem(
                swatchModifier = Modifier
                    .size(width = 14.dp, height = 10.dp)
                    .background(style.track, swatch),
                text = stringResource(R.string.home_legend_free),
                color = style.legendText
            )
        }
    }
}

@Composable
private fun LegendItem(
    swatchModifier: Modifier,
    text: String,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = swatchModifier)
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

/** 让空态/错误态也能下拉刷新：套一层可滚动容器。 */
@Composable
private fun ScrollableContent(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        content()
    }
}

/** 冷启动骨架：形状照抄卡片（徽章 + 两行文字 + 时间条），避免加载完内容跳动。 */
@Composable
private fun HomeSkeletonList() {
    val style = rememberGlassStyle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        repeat(4) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 214.dp),
                shape = RoundedCornerShape(24.dp),
                color = style.cardFill,
                border = BorderStroke(1.dp, style.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        SkeletonBox(
                            modifier = Modifier.size(60.dp),
                            shape = RoundedCornerShape(16.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SkeletonBox(
                                modifier = Modifier
                                    .fillMaxWidth(0.42f)
                                    .height(18.dp)
                            )
                            SkeletonBox(
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .height(22.dp)
                            )
                        }
                    }
                    SkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth(0.36f)
                            .height(24.dp)
                    )
                    SkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                    )
                }
            }
        }
    }
}

/**
 * 空状态分两种，别用一句话糊过去：闭馆 / 当前时段没结果。
 * 只有「没结果」才给「查看 1 小时后」，闭馆时点了也没用。
 */
@Composable
private fun HomeEmptyState(
    isClosed: Boolean,
    onSeeOneHour: () -> Unit
) {
    val style = rememberGlassStyle()
    val title = if (isClosed) R.string.home_closed_message else R.string.home_empty_message
    val hint = if (isClosed) R.string.home_closed_hint else R.string.home_empty_hint

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 72.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = style.glassFill,
            border = BorderStroke(1.dp, style.glassBorder),
            shadowElevation = 8.dp,
            modifier = Modifier.size(88.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = style.reasonText,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = style.title,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(hint),
            style = MaterialTheme.typography.bodySmall,
            color = style.subtitle,
            textAlign = TextAlign.Center
        )
        if (!isClosed) {
            Spacer(Modifier.height(24.dp))
            Button(onClick = onSeeOneHour) {
                Text(stringResource(R.string.home_see_one_hour))
            }
        }
    }
}




