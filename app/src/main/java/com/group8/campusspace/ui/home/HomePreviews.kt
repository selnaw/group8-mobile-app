package com.group8.campusspace.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group8.campusspace.domain.model.Equipment
import com.group8.campusspace.domain.model.RoomCard
import com.group8.campusspace.ui.home.components.RoomCardItem
import com.group8.campusspace.ui.home.components.TimeFilterRow
import com.group8.campusspace.ui.theme.BackgroundLight
import com.group8.campusspace.ui.theme.CampusSpaceTheme
import java.time.LocalTime

private val previewRooms = listOf(
    RoomCard(
        roomId = "b1-1-101",
        buildingId = "b1",
        buildingName = "博学楼",
        roomNo = "101",
        floor = 1,
        capacity = 30,
        equipment = listOf(Equipment.SOCKET, Equipment.AIR_CONDITIONER, Equipment.PROJECTOR),
        distanceMeters = 165,
        freeUntil = LocalTime.of(22, 30),
        nextCourseTime = null,
        recommendReason = "离你约 165 米 · 今天剩余时间无课",
        isFavorite = false
    ),
    RoomCard(
        roomId = "b1-1-106",
        buildingId = "b1",
        buildingName = "博学楼",
        roomNo = "106",
        floor = 1,
        capacity = 40,
        equipment = listOf(Equipment.AIR_CONDITIONER, Equipment.WINDOW),
        distanceMeters = 190,
        freeUntil = LocalTime.of(15, 40),
        nextCourseTime = LocalTime.of(16, 0),
        recommendReason = "离你约 190 米 · 下一节课 16:00",
        isFavorite = false
    )
)

/** 首页样式调试用：改卡片/筛选条样式时不用每次装包。 */
@Preview(name = "首页 · 列表", showBackground = true, widthDp = 380, heightDp = 760)
@Composable
private fun HomeListPreview() {
    CampusSpaceTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TimeFilterRow(selected = TimeFilter.NOW, onSelect = {})
            previewRooms.forEach { room ->
                RoomCardItem(room = room)
            }
        }
    }
}

