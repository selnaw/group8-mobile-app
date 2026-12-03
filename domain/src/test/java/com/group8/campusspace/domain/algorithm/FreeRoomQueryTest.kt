package com.group8.campusspace.domain.algorithm

import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.model.TimeRange
import java.time.LocalTime
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeRoomQueryTest {

    private val mathSession = CourseSession(
        classroomId = "r1",
        courseName = "高等数学",
        dayOfWeek = 1,
        startSlot = 3,
        endSlot = 4
    )

    @Test
    fun `区间在课程结束时开始不算重叠`() {
        assertFalse(
            FreeRoomQuery.overlaps(
                mathSession,
                TimeRange(LocalTime.of(11, 40), LocalTime.of(12, 40))
            )
        )
    }

    @Test
    fun `区间在课程开始时结束不算重叠`() {
        assertFalse(
            FreeRoomQuery.overlaps(
                mathSession,
                TimeRange(LocalTime.of(9, 0), LocalTime.of(10, 0))
            )
        )
    }

    @Test
    fun `课程落在区间内部判定为重叠`() {
        assertTrue(
            FreeRoomQuery.overlaps(
                mathSession,
                TimeRange(LocalTime.of(9, 30), LocalTime.of(10, 10))
            )
        )
    }

    @Test
    fun `区间内有课程时不算连续空闲`() {
        assertFalse(
            FreeRoomQuery.isContinuousFree(
                listOf(mathSession),
                TimeRange(LocalTime.of(9, 0), LocalTime.of(11, 0))
            )
        )
    }

    @Test
    fun `区间在课程之前算连续空闲`() {
        assertTrue(
            FreeRoomQuery.isContinuousFree(
                listOf(mathSession),
                TimeRange(LocalTime.of(8, 0), LocalTime.of(9, 0))
            )
        )
    }

    @Test
    fun `超出教学楼开放时间的区间不算空闲`() {
        assertFalse(
            FreeRoomQuery.isContinuousFree(
                emptyList(),
                TimeRange(LocalTime.of(21, 0), LocalTime.of(23, 0))
            )
        )
    }
}
