package com.group8.campusspace.ui.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.group8.campusspace.domain.model.BuildingOccupancy
import com.group8.campusspace.domain.model.Classroom
import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.model.Equipment
import com.group8.campusspace.domain.model.RoomAvailability
import com.group8.campusspace.ui.detail.components.RoomTimeline
import com.group8.campusspace.ui.heatmap.components.BuildingOccupancyCard
import com.group8.campusspace.ui.heatmap.components.RoomGridCell
import com.group8.campusspace.ui.theme.CampusSpaceTheme
import java.time.Instant
import java.time.LocalTime

private val sampleRoom = Classroom(
    id = "b1-1-1",
    buildingId = "b1",
    buildingName = "明德楼",
    floor = 1,
    roomNo = "101",
    capacity = 40,
    equipment = listOf(Equipment.SOCKET, Equipment.AIR_CONDITIONER),
    distanceMeters = 120
)

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BuildingOccupancyCardPreview() {
    CampusSpaceTheme {
        Column(Modifier.padding(16.dp)) {
            BuildingOccupancyCard(
                building = BuildingOccupancy(
                    buildingId = "b1",
                    buildingName = "明德楼",
                    freeRate = 0.72f,
                    freeRoomCount = 13,
                    totalRoomCount = 18,
                    lastUpdated = Instant.now()
                ),
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun RoomGridCellPreview() {
    CampusSpaceTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoomGridCell(
                availability = RoomAvailability(
                    room = sampleRoom,
                    isFreeNow = true,
                    freeUntil = LocalTime.of(16, 30),
                    nextCourseTime = null
                ),
                onClick = {}
            )
            RoomGridCell(
                availability = RoomAvailability(
                    room = sampleRoom.copy(roomNo = "102"),
                    isFreeNow = false,
                    freeUntil = LocalTime.of(15, 40),
                    nextCourseTime = LocalTime.of(16, 0)
                ),
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun RoomTimelinePreview() {
    CampusSpaceTheme {
        Column(Modifier.padding(16.dp)) {
            RoomTimeline(
                sessions = listOf(
                    CourseSession("b1-1-1", "高等数学", 1, 1, 2),
                    CourseSession("b1-1-1", "数据结构", 1, 5, 6)
                ),
                dayOfWeek = 1,
                now = LocalTime.of(10, 30),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
