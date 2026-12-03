package com.group8.campusspace.testutil

import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.model.Building
import com.group8.campusspace.domain.model.Classroom
import com.group8.campusspace.domain.model.CourseSession
import java.time.Instant

/** 内存版 Repository，避免单元测试依赖 Android assets。 */
class FakeRoomRepository(
    private val classrooms: List<Classroom> = emptyList(),
    private val sessions: List<CourseSession> = emptyList(),
    private val buildings: List<Building> = emptyList()
) : RoomRepository {

    override suspend fun getBuildings(): List<Building> = buildings

    override suspend fun getClassrooms(): List<Classroom> = classrooms

    override suspend fun getSessions(
        classroomId: String,
        dayOfWeek: Int
    ): List<CourseSession> = sessions
        .filter { it.classroomId == classroomId && it.dayOfWeek == dayOfWeek }
        .sortedBy { it.startSlot }

    override suspend fun getClassroom(roomId: String): Classroom? =
        classrooms.firstOrNull { it.id == roomId }

    override suspend fun getSessionsForDay(dayOfWeek: Int): List<CourseSession> = sessions
        .filter { it.dayOfWeek == dayOfWeek }
        .sortedBy { it.startSlot }

    override suspend fun getLastUpdated(): Instant = Instant.parse("2026-12-03T08:00:00Z")
}
