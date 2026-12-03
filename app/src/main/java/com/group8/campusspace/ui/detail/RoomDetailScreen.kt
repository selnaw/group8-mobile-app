package com.group8.campusspace.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group8.campusspace.R
import com.group8.campusspace.domain.model.OccupancyLevel
import com.group8.campusspace.domain.model.RoomDetail
import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.time.ClassSlots
import com.group8.campusspace.ui.common.formatHm
import com.group8.campusspace.ui.common.icon
import com.group8.campusspace.ui.common.label
import com.group8.campusspace.ui.common.rememberCurrentTime
import com.group8.campusspace.ui.components.DetailSkeleton
import com.group8.campusspace.ui.components.EmptyState
import com.group8.campusspace.ui.components.ErrorState
import com.group8.campusspace.ui.detail.components.RoomTimeline
import com.group8.campusspace.ui.style.CampusGlassBackground
import com.group8.campusspace.ui.style.GlassChip
import com.group8.campusspace.ui.style.rememberGlassStyle
import com.group8.campusspace.ui.theme.occupancyColor
import java.time.LocalDate

@Composable
fun RoomDetailScreen(
    repository: RoomRepository,
    roomId: String,
    onBack: () -> Unit,
    viewModel: RoomDetailViewModel = viewModel(
        factory = RoomDetailViewModel.factory(roomId, repository)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val style = rememberGlassStyle()
    val detail = state.detail
    var favorite by rememberSaveable(detail?.room?.roomId) {
        mutableStateOf(detail?.room?.isFavorite ?: false)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CampusGlassBackground(style)

        Scaffold(containerColor = Color.Transparent) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.detail_title),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = style.title
                    )
                    GlassCircleButton(
                        icon = if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(
                            if (favorite) R.string.unfavorite else R.string.favorite
                        ),
                        onClick = { favorite = !favorite },
                        tint = if (favorite) style.reasonText else null
                    )
                }

                when {
                    state.isLoading -> DetailSkeleton()
                    state.errorMessage != null -> ErrorState(
                        message = state.errorMessage.orEmpty(),
                        onRetry = viewModel::retry
                    )
                    detail == null -> EmptyState(message = stringResource(R.string.empty_title))
                    else -> RoomDetailContent(
                        detail = detail,
                        isFreeNow = state.isFreeNow
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color? = null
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
            tint = tint ?: style.iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun RoomDetailContent(
    detail: RoomDetail,
    isFreeNow: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HeaderCard(detail = detail, isFreeNow = isFreeNow) }
        item { TimelineCard(detail = detail) }
        item { RecommendCard(reason = detail.room.recommendReason) }
    }
}

/** 顶部信息卡：大号教室号徽章 + 楼层/容量/设备 + 一句当前状态。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeaderCard(
    detail: RoomDetail,
    isFreeNow: Boolean
) {
    val style = rememberGlassStyle()
    val shape = RoundedCornerShape(24.dp)
    val level = if (isFreeNow) OccupancyLevel.FREE else OccupancyLevel.BUSY
    val statusColor = occupancyColor(level)
    val pillShape = RoundedCornerShape(10.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = style.cardFill,
        border = BorderStroke(1.dp, style.cardBorder),
        shadowElevation = style.cardShadow
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .background(style.badgeBrush, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = detail.room.roomNo,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = style.badgeText
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            R.string.room_building_floor_format,
                            detail.room.buildingName,
                            detail.room.floor
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = style.title
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassChip(
                            text = stringResource(R.string.capacity_format, detail.room.capacity)
                        )
                        GlassChip(
                            text = stringResource(
                                R.string.distance_format,
                                detail.room.distanceMeters
                                )
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .background(
                        if (isFreeNow) style.freeFill else Color(0x1AF87171),
                        pillShape
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = stringResource(
                        if (isFreeNow) R.string.detail_free_now_desc else R.string.detail_in_class_desc
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (isFreeNow) R.string.free_until_format else R.string.occupied_until_format,
                        detail.freeUntil.formatHm()
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = style.subtitle
                )
            }

            Spacer(Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                detail.room.equipment.forEach { equipment ->
                    GlassChip(icon = equipment.icon(), text = equipment.label())
                }
            }
        }
    }
}

/** 今日占用卡：一条 8:00–22:30 的粗时间轴 + 每节课的时间/课程名。 */
@Composable
private fun TimelineCard(detail: RoomDetail) {
    val style = rememberGlassStyle()
    val dayOfWeek = LocalDate.now().dayOfWeek.value
    val now = rememberCurrentTime()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = style.cardFill,
        border = BorderStroke(1.dp, style.cardBorder),
        shadowElevation = style.cardShadow
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = stringResource(R.string.timeline_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = style.title
            )
            Spacer(Modifier.height(12.dp))
            RoomTimeline(
                sessions = detail.sessions,
                dayOfWeek = dayOfWeek,
                now = now
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TimeLabel(ClassSlots.dayStart.formatHm())
                TimeLabel("14:00")
                TimeLabel(ClassSlots.dayEnd.formatHm())
            }
            Spacer(Modifier.height(14.dp))

            if (detail.sessions.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_more_course),
                    style = MaterialTheme.typography.bodySmall,
                    color = style.subtitle
                )
            } else {
                detail.sessions.forEach { session ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${ClassSlots.sessionStart(session).formatHm()} - " +
                                ClassSlots.sessionEnd(session).formatHm(),
                            style = MaterialTheme.typography.bodySmall,
                            color = style.subtitle
                        )
                        Text(
                            text = session.courseName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = style.title
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeLabel(text: String) {
    val style = rememberGlassStyle()
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = style.subtitle
    )
}

/** 推荐理由卡：淡蓝紫渐变玻璃，跟首页的"推荐"语气呼应。 */
@Composable
private fun RecommendCard(reason: String) {
    val style = rememberGlassStyle()
    val gradient = if (style.dark) {
        Brush.linearGradient(
            listOf(Color(0xFF1B2A5E).copy(alpha = 0.9f), Color(0xFF3A2170).copy(alpha = 0.9f))
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFFEAF1FF), Color(0xFFF1EAFF))
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, style.cardBorder),
        shadowElevation = style.cardShadow
    ) {
        Box(modifier = Modifier.background(gradient)) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = style.reasonText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.recommend_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = style.reasonText
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = style.title
                )
            }
        }
    }
}

