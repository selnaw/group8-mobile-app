package com.group8.campusspace.domain.usecase

import com.group8.campusspace.domain.model.Classroom
import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.model.Equipment
import com.group8.campusspace.domain.model.RoomFilters
import com.group8.campusspace.domain.model.TimeRange
import com.group8.campusspace.testutil.FakeRoomRepository
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GetFreeRoomsUseCaseTest {

    private val day = 1
    private val now = LocalTime.of(10, 0)

    private val roomA = classroom(
        id = "r1",
        distanceMeters = 100,
        capacity = 40,
        equipment = listOf(Equipment.SOCKET, Equipment.AIR_CONDITIONER)
    )
    private val roomB = classroom(
        id = "r2",
        distanceMeters = 300,
        capacity = 60,
        equipment = listOf(Equipment.SOCKET)
    )
    private val roomC = classroom(
        id = "r3",
        distanceMeters = 200,
        capacity = 40,
        equipment = emptyList()
    )

    private val sessions = listOf(
        session("r1", startSlot = 3, endSlot = 4),
        session("r2", startSlot = 5, endSlot = 6)
    )

    private val useCase = GetFreeRoomsUseCase(
        FakeRoomRepository(
            classrooms = listOf(roomA, roomB, roomC),
            sessions = sessions
        )
    )

    @Test
    fun `查询现在有空时排除正在上课的教室`() = runTest {
        val result = useCase(
            range = TimeRange(LocalTime.of(10, 0), LocalTime.of(11, 0)),
            now = now,
            dayOfWeek = day
        )

        assertEquals(listOf("r3", "r2"), result.map { it.roomId })
    }

    @Test
    fun `两小时连续空闲排除中间有课的教室`() = runTest {
        val result = useCase(
            range = TimeRange(LocalTime.of(14, 0), LocalTime.of(16, 0)),
            now = now,
            dayOfWeek = day
        )

        assertEquals(listOf("r3", "r1"), result.map { it.roomId })
    }

    @Test
    fun `查询时间在课程结束后可以重新纳入`() = runTest {
        val result = useCase(
            range = TimeRange(LocalTime.of(11, 40), LocalTime.of(12, 40)),
            now = now,
            dayOfWeek = day
        )

        assertTrue(result.any { it.roomId == "r1" })
    }

    @Test
    fun `设备筛选只保留命中全部要求的教室`() = runTest {
        val result = useCase(
            range = TimeRange(LocalTime.of(10, 0), LocalTime.of(11, 0)),
            filters = RoomFilters(requiredEquipment = setOf(Equipment.SOCKET)),
            now = now,
            dayOfWeek = day
        )

        assertEquals(listOf("r2"), result.map { it.roomId })
    }

    @Test
    fun `只看收藏时返回收藏列表中的教室`() = runTest {
        val result = useCase(
            range = TimeRange(LocalTime.of(10, 0), LocalTime.of(11, 0)),
            filters = RoomFilters(
                onlyFavorite = true,
                favoriteRoomIds = setOf("r2")
            ),
            now = now,
            dayOfWeek = day
        )

        assertEquals(listOf("r2"), result.map { it.roomId })
        assertTrue(result.single().isFavorite)
    }

    @Test
    fun `超出教学楼开放时间返回空列表`() = runTest {
        val result = useCase(
            range = TimeRange(LocalTime.of(21, 0), LocalTime.of(23, 0)),
            now = now,
            dayOfWeek = day
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun `推荐理由与下一节有课时间正确`() = runTest {
        val result = useCase(
            range = TimeRange(LocalTime.of(10, 0), LocalTime.of(11, 0)),
            now = now,
            dayOfWeek = day
        )

        val roomB = result.first { it.roomId == "r2" }
        assertEquals(LocalTime.of(14, 0), roomB.nextCourseTime)
        assertEquals("离你约 300 米 · 未来 2 小时无课", roomB.recommendReason)

        val roomC = result.first { it.roomId == "r3" }
        assertEquals("离你约 200 米 · 今天剩余时间无课", roomC.recommendReason)
        assertFalse(roomC.isFavorite)
    }

    private fun classroom(
        id: String,
        distanceMeters: Int,
        capacity: Int,
        equipment: List<Equipment>
    ): Classroom = Classroom(
        id = id,
        buildingId = "b1",
        buildingName = "明德楼",
        floor = 1,
        roomNo = id,
        capacity = capacity,
        equipment = equipment,
        distanceMeters = distanceMeters
    )

    private fun session(
        roomId: String,
        startSlot: Int,
        endSlot: Int
    ): CourseSession = CourseSession(
        classroomId = roomId,
        courseName = "课程 $roomId",
        dayOfWeek = day,
        startSlot = startSlot,
        endSlot = endSlot
    )
}
