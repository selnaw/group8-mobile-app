package com.group8.campusspace.domain.time

import com.group8.campusspace.domain.model.CourseSession
import java.time.LocalTime

/**
 * 全组统一的节次定义（1—12 节）。
 * UI 与数据层都必须引用这里，不允许各自硬编码上课时间。
 */
object ClassSlots {

    data class Slot(
        val index: Int,
        val start: LocalTime,
        val end: LocalTime
    )

    val slots: List<Slot> = listOf(
        Slot(1, LocalTime.of(8, 0), LocalTime.of(8, 45)),
        Slot(2, LocalTime.of(8, 55), LocalTime.of(9, 40)),
        Slot(3, LocalTime.of(10, 0), LocalTime.of(10, 45)),
        Slot(4, LocalTime.of(10, 55), LocalTime.of(11, 40)),
        Slot(5, LocalTime.of(14, 0), LocalTime.of(14, 45)),
        Slot(6, LocalTime.of(14, 55), LocalTime.of(15, 40)),
        Slot(7, LocalTime.of(16, 0), LocalTime.of(16, 45)),
        Slot(8, LocalTime.of(16, 55), LocalTime.of(17, 40)),
        Slot(9, LocalTime.of(19, 0), LocalTime.of(19, 45)),
        Slot(10, LocalTime.of(19, 55), LocalTime.of(20, 40)),
        Slot(11, LocalTime.of(20, 50), LocalTime.of(21, 35)),
        Slot(12, LocalTime.of(21, 45), LocalTime.of(22, 30))
    )

    val dayStart: LocalTime = slots.first().start
    val dayEnd: LocalTime = slots.last().end

    fun slotOf(index: Int): Slot? = slots.firstOrNull { it.index == index }

    fun sessionStart(session: CourseSession): LocalTime =
        slotOf(session.startSlot)?.start ?: dayStart

    fun sessionEnd(session: CourseSession): LocalTime =
        slotOf(session.endSlot)?.end ?: dayEnd

    fun isActive(session: CourseSession, dayOfWeek: Int, time: LocalTime): Boolean =
        session.dayOfWeek == dayOfWeek &&
            time >= sessionStart(session) &&
            time < sessionEnd(session)

    /** 当前时刻所在节次，课间返回 null。 */
    fun currentSlot(time: LocalTime): Slot? =
        slots.firstOrNull { time >= it.start && time < it.end }

    /** 接下来最近的一节未开始课程。 */
    fun nextSession(
        sessions: List<CourseSession>,
        dayOfWeek: Int,
        time: LocalTime
    ): CourseSession? =
        sessions
            .filter { it.dayOfWeek == dayOfWeek && sessionStart(it) > time }
            .minByOrNull { sessionStart(it) }

    /** 现在可以自习到几点：正在上课则到下课，否则到下一节课开始。 */
    fun freeUntil(
        sessions: List<CourseSession>,
        dayOfWeek: Int,
        time: LocalTime
    ): LocalTime {
        val active = sessions.firstOrNull { isActive(it, dayOfWeek, time) }
        if (active != null) return sessionEnd(active)
        return nextSession(sessions, dayOfWeek, time)
            ?.let { sessionStart(it) }
            ?: dayEnd
    }

    fun isOccupiedAt(session: CourseSession, slotIndex: Int, dayOfWeek: Int): Boolean =
        session.dayOfWeek == dayOfWeek && slotIndex in session.startSlot..session.endSlot
}
