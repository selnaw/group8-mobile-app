package com.group8.campusspace.domain.time

import com.group8.campusspace.domain.model.CourseSession
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassSlotsTest {

    private val morningSession = CourseSession(
        classroomId = "r1",
        courseName = "高等数学",
        dayOfWeek = 1,
        startSlot = 3,
        endSlot = 4
    )

    private val afternoonSession = CourseSession(
        classroomId = "r1",
        courseName = "数据结构",
        dayOfWeek = 1,
        startSlot = 5,
        endSlot = 6
    )

    @Test
    fun `session start and end map to slot times`() {
        assertEquals(LocalTime.of(10, 0), ClassSlots.sessionStart(morningSession))
        assertEquals(LocalTime.of(11, 40), ClassSlots.sessionEnd(morningSession))
    }

    @Test
    fun `session is active only inside its time range`() {
        assertTrue(ClassSlots.isActive(morningSession, 1, LocalTime.of(10, 30)))
        assertFalse(ClassSlots.isActive(morningSession, 1, LocalTime.of(9, 50)))
        assertFalse(ClassSlots.isActive(morningSession, 1, LocalTime.of(11, 40)))
        assertFalse(ClassSlots.isActive(morningSession, 2, LocalTime.of(10, 30)))
    }

    @Test
    fun `free until next class start when currently free`() {
        assertEquals(
            LocalTime.of(10, 0),
            ClassSlots.freeUntil(listOf(morningSession), 1, LocalTime.of(9, 0))
        )
    }

    @Test
    fun `free until class end when currently in class`() {
        assertEquals(
            LocalTime.of(11, 40),
            ClassSlots.freeUntil(listOf(morningSession), 1, LocalTime.of(10, 30))
        )
    }

    @Test
    fun `free until day end when no session left`() {
        assertEquals(
            ClassSlots.dayEnd,
            ClassSlots.freeUntil(emptyList(), 1, LocalTime.of(15, 0))
        )
    }

    @Test
    fun `next session returns the nearest upcoming class`() {
        val next = ClassSlots.nextSession(
            sessions = listOf(morningSession, afternoonSession),
            dayOfWeek = 1,
            time = LocalTime.of(9, 0)
        )
        assertEquals(morningSession, next)
    }

    @Test
    fun `slot occupation matches session range`() {
        assertTrue(ClassSlots.isOccupiedAt(morningSession, 3, 1))
        assertTrue(ClassSlots.isOccupiedAt(morningSession, 4, 1))
        assertFalse(ClassSlots.isOccupiedAt(morningSession, 5, 1))
        assertFalse(ClassSlots.isOccupiedAt(morningSession, 3, 2))
    }
}
