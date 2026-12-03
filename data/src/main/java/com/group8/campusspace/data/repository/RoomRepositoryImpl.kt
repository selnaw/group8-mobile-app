package com.group8.campusspace.data.repository

import com.group8.campusspace.data.local.AcademicCalendar
import com.group8.campusspace.data.local.RoomDataSource
import com.group8.campusspace.data.local.dto.ClassroomDto
import com.group8.campusspace.data.local.dto.SessionDto
import com.group8.campusspace.domain.model.Building
import com.group8.campusspace.domain.model.Classroom
import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.model.Equipment
import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.time.WeekRangeParser
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Repository 默认实现：DataSource 负责取数据，本类负责 DTO 映射、周次过滤与内存缓存。
 * 替换数据源（Mock → 教务接口）时不需要修改任何 UseCase。
 */
class RoomRepositoryImpl(
    private val dataSource: RoomDataSource,
    private val today: () -> LocalDate = { LocalDate.now() }
) : RoomRepository {

    private data class Snapshot(
        val buildings: List<Building>,
        val classrooms: List<Classroom>,
        val sessions: List<SessionRecord>,
        val lastUpdated: Instant
    )

    private data class SessionRecord(
        val session: CourseSession,
        val weeks: WeekRangeParser.WeekRange
    )

    private val mutex = Mutex()
    private var cached: Snapshot? = null

    private suspend fun snapshot(): Snapshot = mutex.withLock {
        cached ?: load().also { cached = it }
    }

    private suspend fun load(): Snapshot = Snapshot(
        buildings = dataSource.loadBuildings().map { Building(id = it.id, name = it.name) },
        classrooms = dataSource.loadClassrooms().map { it.toDomain() },
        sessions = dataSource.loadSessions().map { it.toRecord() },
        lastUpdated = Instant.now()
    )

    override suspend fun getBuildings(): List<Building> = snapshot().buildings

    override suspend fun getClassrooms(): List<Classroom> = snapshot().classrooms

    override suspend fun getClassroom(roomId: String): Classroom? =
        snapshot().classrooms.firstOrNull { it.id == roomId }

    override suspend fun getSessions(classroomId: String, dayOfWeek: Int): List<CourseSession> =
        sessionsOn(dayOfWeek).filter { it.classroomId == classroomId }

    override suspend fun getSessionsForDay(dayOfWeek: Int): List<CourseSession> =
        sessionsOn(dayOfWeek)

    override suspend fun getLastUpdated(): Instant = snapshot().lastUpdated

    private suspend fun sessionsOn(dayOfWeek: Int): List<CourseSession> {
        val week = AcademicCalendar.weekOf(today())
        return snapshot().sessions
            .asSequence()
            .filter { it.session.dayOfWeek == dayOfWeek && it.weeks.contains(week) }
            .map { it.session }
            .sortedBy { it.startSlot }
            .toList()
    }

    private fun ClassroomDto.toDomain(): Classroom = Classroom(
        id = id,
        buildingId = buildingId,
        buildingName = buildingName,
        floor = floor,
        roomNo = roomNo,
        capacity = capacity,
        equipment = equipment.map(Equipment::valueOf),
        distanceMeters = distanceMeters
    )

    private fun SessionDto.toRecord(): SessionRecord = SessionRecord(
        session = CourseSession(
            classroomId = classroomId,
            courseName = courseName,
            dayOfWeek = dayOfWeek,
            startSlot = startSlot,
            endSlot = endSlot,
            weeks = weeks
        ),
        weeks = WeekRangeParser.parse(weeks)
    )
}
