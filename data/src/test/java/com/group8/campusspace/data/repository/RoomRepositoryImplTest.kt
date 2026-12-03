package com.group8.campusspace.data.repository

import com.group8.campusspace.data.local.AcademicCalendar
import com.group8.campusspace.data.local.RoomDataSource
import com.group8.campusspace.data.local.dto.BuildingDto
import com.group8.campusspace.data.local.dto.ClassroomDto
import com.group8.campusspace.data.local.dto.SessionDto
import com.group8.campusspace.domain.model.Equipment
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomRepositoryImplTest {

    private class FakeDataSource(
        private val buildings: List<BuildingDto> = emptyList(),
        private val classrooms: List<ClassroomDto> = emptyList(),
        private val sessions: List<SessionDto> = emptyList()
    ) : RoomDataSource {

        override suspend fun loadBuildings(): List<BuildingDto> = buildings

        override suspend fun loadClassrooms(): List<ClassroomDto> = classrooms

        override suspend fun loadSessions(): List<SessionDto> = sessions
    }

    private val classroomDto = ClassroomDto(
        id = "b1-1-1",
        buildingId = "b1",
        buildingName = "明德楼",
        floor = 1,
        roomNo = "101",
        capacity = 40,
        equipment = listOf("SOCKET", "PROJECTOR"),
        distanceMeters = 120
    )

    @Test
    fun `DTO 映射为领域模型并记录更新时间`() = runTest {
        val repository = RoomRepositoryImpl(
            FakeDataSource(
                buildings = listOf(BuildingDto(id = "b1", name = "明德楼")),
                classrooms = listOf(classroomDto)
            )
        )

        assertEquals("明德楼", repository.getBuildings().single().name)
        val room = repository.getClassroom("b1-1-1")
        assertEquals(listOf(Equipment.SOCKET, Equipment.PROJECTOR), room?.equipment)
        assertTrue(repository.getLastUpdated().isAfter(Instant.EPOCH))
    }

    @Test
    fun `单双周课程按当前教学周过滤`() = runTest {
        val dataSource = FakeDataSource(
            classrooms = listOf(classroomDto),
            sessions = listOf(
                SessionDto("b1-1-1", "高等数学", dayOfWeek = 3, startSlot = 1, endSlot = 2, weeks = "1-16/even"),
                SessionDto("b1-1-1", "大学英语", dayOfWeek = 3, startSlot = 3, endSlot = 4, weeks = "1-16/odd")
            )
        )

        // 2026-09-14 为第 2 教学周，偶数周
        val evenWeek = RoomRepositoryImpl(
            dataSource = dataSource,
            today = { LocalDate.of(2026, 9, 14) }
        )
        assertEquals(listOf("高等数学"), evenWeek.getSessionsForDay(3).map { it.courseName })

        // 2026-09-21 为第 3 教学周，奇数周
        val oddWeek = RoomRepositoryImpl(
            dataSource = dataSource,
            today = { LocalDate.of(2026, 9, 21) }
        )
        assertEquals(listOf("大学英语"), oddWeek.getSessionsForDay(3).map { it.courseName })
    }

    @Test
    fun `开学前不返回任何课程`() = runTest {
        val repository = RoomRepositoryImpl(
            FakeDataSource(
                sessions = listOf(
                    SessionDto("b1-1-1", "高等数学", dayOfWeek = 3, startSlot = 1, endSlot = 2)
                )
            ),
            today = { LocalDate.of(2026, 9, 1) }
        )

        assertTrue(repository.getSessionsForDay(3).isEmpty())
    }

    @Test
    fun `按星期筛选课程`() = runTest {
        val dataSource = FakeDataSource(
            sessions = listOf(
                SessionDto("b1-1-1", "高等数学", dayOfWeek = 1, startSlot = 1, endSlot = 2),
                SessionDto("b1-1-1", "大学英语", dayOfWeek = 2, startSlot = 3, endSlot = 4)
            )
        )
        val repository = RoomRepositoryImpl(
            dataSource = dataSource,
            today = { LocalDate.of(2026, 9, 9) }
        )

        assertEquals(listOf("高等数学"), repository.getSessionsForDay(1).map { it.courseName })
        assertEquals(listOf("大学英语"), repository.getSessions("b1-1-1", 2).map { it.courseName })
    }

    @Test
    fun `教学周按开学日期换算`() {
        assertEquals(1, AcademicCalendar.weekOf(LocalDate.of(2026, 9, 7)))
        assertEquals(1, AcademicCalendar.weekOf(LocalDate.of(2026, 9, 13)))
        assertEquals(2, AcademicCalendar.weekOf(LocalDate.of(2026, 9, 14)))
        assertEquals(0, AcademicCalendar.weekOf(LocalDate.of(2026, 9, 1)))
    }
}
