package com.group8.campusspace.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group8.campusspace.R
import com.group8.campusspace.data.repository.RoomRepository
import com.group8.campusspace.domain.model.OccupancyLevel
import com.group8.campusspace.domain.model.RoomDetail
import com.group8.campusspace.domain.time.ClassSlots
import com.group8.campusspace.ui.common.formatHm
import com.group8.campusspace.ui.components.EmptyState
import com.group8.campusspace.ui.components.EquipmentChip
import com.group8.campusspace.ui.components.ErrorState
import com.group8.campusspace.ui.components.LoadingState
import com.group8.campusspace.ui.detail.components.RoomTimeline
import com.group8.campusspace.ui.theme.occupancyColor
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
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
    val detail = state.detail
    var favorite by rememberSaveable(detail?.room?.roomId) {
        mutableStateOf(detail?.room?.isFavorite ?: false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.detail_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { favorite = !favorite }) {
                        Icon(
                            imageVector = if (favorite) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Filled.FavoriteBorder
                            },
                            contentDescription = stringResource(
                                if (favorite) R.string.unfavorite else R.string.favorite
                            ),
                            tint = if (favorite) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                LocalContentColor.current
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading -> LoadingState()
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

@Composable
private fun RoomDetailContent(
    detail: RoomDetail,
    isFreeNow: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { HeaderCard(detail = detail, isFreeNow = isFreeNow) }
        item { TimelineCard(detail = detail) }
        item { InfoCard(detail = detail) }
        item { RecommendCard(reason = detail.room.recommendReason) }
    }
}

@Composable
private fun HeaderCard(
    detail: RoomDetail,
    isFreeNow: Boolean
) {
    val level = if (isFreeNow) OccupancyLevel.FREE else OccupancyLevel.BUSY
    val statusColor = occupancyColor(level)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = detail.room.roomNo,
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.room_building_floor_format,
                            detail.room.buildingName,
                            detail.room.floor
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(
                    if (isFreeNow) {
                        R.string.detail_free_now_desc
                    } else {
                        R.string.detail_in_class_desc
                    }
                ),
                style = MaterialTheme.typography.titleMedium,
                color = statusColor
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    if (isFreeNow) R.string.free_until_format else R.string.occupied_until_format,
                    detail.freeUntil.formatHm()
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TimelineCard(detail: RoomDetail) {
    val dayOfWeek = LocalDate.now().dayOfWeek.value
    val now = remember { LocalTime.now() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.timeline_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(12.dp))
            RoomTimeline(
                sessions = detail.sessions,
                dayOfWeek = dayOfWeek,
                currentSlotIndex = ClassSlots.currentSlot(now)?.index
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TimeLabel(ClassSlots.dayStart.formatHm())
                TimeLabel("14:00")
                TimeLabel(ClassSlots.dayEnd.formatHm())
            }
            Spacer(Modifier.height(12.dp))
            if (detail.sessions.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_more_course),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                detail.sessions.forEach { session ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${ClassSlots.sessionStart(session).formatHm()} - " +
                                ClassSlots.sessionEnd(session).formatHm(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = session.courseName,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun InfoCard(detail: RoomDetail) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row {
                Text(
                    text = stringResource(R.string.capacity_format, detail.room.capacity),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = stringResource(
                        R.string.distance_format,
                        detail.room.distanceMeters
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                detail.room.equipment.forEach { equipment ->
                    EquipmentChip(equipment = equipment)
                }
            }
        }
    }
}

@Composable
private fun RecommendCard(reason: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.recommend_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = reason,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
