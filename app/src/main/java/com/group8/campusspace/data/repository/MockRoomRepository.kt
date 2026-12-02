package com.group8.campusspace.data.repository

import com.group8.campusspace.domain.model.Building
import com.group8.campusspace.domain.model.Classroom
import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.model.Equipment

/**
 * 课程项目用的本地模拟数据：3 栋楼 × 3 层 × 6 间教室。
 * 课程按固定规则生成，保证热力图能同时出现绿 / 黄 / 红三种状态。
 */
class MockRoomRepository : RoomRepository {

    private val buildings = listOf(
        Building(id = "b1", name = "明德楼"),
        Building(id = "b2", name = "博学楼"),
        Building(id = "b3", name = "致远楼")
    )

    private val classrooms: List<Classroom> = buildList {
        buildings.forEachIndexed { buildingIndex, building ->
            for (floor in 1..3) {
                for (roomIndex in 1..6) {
                    add(
                        Classroom(
                            id = "${building.id}-$floor-$roomIndex",
                            buildingId = building.id,
                            buildingName = building.name,
                            floor = floor,
                            roomNo = "$floor${roomIndex.toString().padStart(2, '0')}",
                            capacity = 30 + (roomIndex % 4) * 10,
                            equipment = equipmentOf(roomIndex),
                            distanceMeters = 80 + buildingIndex * 60 + floor * 20 + roomIndex * 5
                        )
                    )
                }
            }
        }
    }

    private val courseNames = listOf(
        "高等数学",
        "大学英语",
        "数据结构",
        "操作系统",
        "计算机网络",
        "线性代数"
    )

    private val sessions: List<CourseSession> = buildList {
        classrooms.forEachIndexed { roomIndex, room ->
            for (day in 1..7) {
                // 1/6 的教室当天完全没课，其余按 1—4 节或 1—2 + 9—10 节排课
                when ((roomIndex + day * 3) % 6) {
                    0 -> add(session(room.id, roomIndex, day, 1, 2))
                    1 -> add(session(room.id, roomIndex + 1, day, 3, 4))
                    2 -> add(session(room.id, roomIndex + 2, day, 5, 6))
                    3 -> add(session(room.id, roomIndex + 3, day, 7, 8))
                    4 -> {
                        add(session(room.id, roomIndex, day, 1, 2))
                        add(session(room.id, roomIndex + 2, day, 9, 10))
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun equipmentOf(roomIndex: Int): List<Equipment> = when (roomIndex % 3) {
        0 -> listOf(Equipment.SOCKET, Equipment.AIR_CONDITIONER, Equipment.PROJECTOR)
        1 -> listOf(Equipment.SOCKET, Equipment.AIR_CONDITIONER)
        else -> listOf(Equipment.AIR_CONDITIONER, Equipment.WHITEBOARD)
    }

    private fun session(
        classroomId: String,
        courseIndex: Int,
        day: Int,
        startSlot: Int,
        endSlot: Int
    ) = CourseSession(
        classroomId = classroomId,
        courseName = courseNames[courseIndex % courseNames.size],
        dayOfWeek = day,
        startSlot = startSlot,
        endSlot = endSlot
    )

    override suspend fun getBuildings(): List<Building> = buildings

    override suspend fun getClassrooms(): List<Classroom> = classrooms

    override suspend fun getSessions(
        classroomId: String,
        dayOfWeek: Int
    ): List<CourseSession> =
        sessions.filter { it.classroomId == classroomId && it.dayOfWeek == dayOfWeek }

    override suspend fun getClassroom(roomId: String): Classroom? =
        classrooms.firstOrNull { it.id == roomId }
}
