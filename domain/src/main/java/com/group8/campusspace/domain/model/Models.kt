package com.group8.campusspace.domain.model

import java.time.Instant
import java.time.LocalTime

/** 教室可用设备。新增枚举值需全组确认。 */
enum class Equipment {
    SOCKET,
    AIR_CONDITIONER,
    PROJECTOR,
    WINDOW,
    WHITEBOARD
}

data class Building(
    val id: String,
    val name: String
)

data class Classroom(
    val id: String,
    val buildingId: String,
    val buildingName: String,
    val floor: Int,
    val roomNo: String,
    val capacity: Int,
    val equipment: List<Equipment>,
    val distanceMeters: Int
)

data class CourseSession(
    val classroomId: String,
    val courseName: String,
    val dayOfWeek: Int,
    val startSlot: Int,
    val endSlot: Int,
    val weeks: String = "1-16"
)

data class RoomCard(
    val roomId: String,
    val buildingId: String,
    val buildingName: String,
    val roomNo: String,
    val floor: Int,
    val capacity: Int,
    val equipment: List<Equipment>,
    val distanceMeters: Int,
    val freeUntil: LocalTime,
    val nextCourseTime: LocalTime?,
    val recommendReason: String,
    val isFavorite: Boolean
)

/** 楼层视图中每间教室的实时状态。 */
data class RoomAvailability(
    val room: Classroom,
    val isFreeNow: Boolean,
    val freeUntil: LocalTime,
    val nextCourseTime: LocalTime?
)

/** 教学楼维度的空闲率聚合。 */
data class BuildingOccupancy(
    val buildingId: String,
    val buildingName: String,
    val freeRate: Float,
    val freeRoomCount: Int,
    val totalRoomCount: Int,
    val lastUpdated: Instant
)

data class RoomDetail(
    val room: RoomCard,
    val sessions: List<CourseSession>,
    val freeUntil: LocalTime,
    val nextCourseTime: LocalTime?
)

/** 热力图配色阈值：>=50% 绿，20%—49% 黄，<20% 红。 */
enum class OccupancyLevel {
    FREE,
    NORMAL,
    BUSY;

    companion object {
        fun fromRate(rate: Float): OccupancyLevel = when {
            rate >= 0.5f -> FREE
            rate >= 0.2f -> NORMAL
            else -> BUSY
        }
    }
}
