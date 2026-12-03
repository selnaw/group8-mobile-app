package com.group8.campusspace.domain.algorithm

import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.model.TimeRange
import com.group8.campusspace.domain.time.ClassSlots

/**
 * 空闲判断的纯函数集合，供首页列表、热力图和详情页共用。
 * 所有区间统一为左闭右开 [start, end)，与 ClassSlots 的节次边界一致。
 */
object FreeRoomQuery {

    fun overlaps(session: CourseSession, range: TimeRange): Boolean =
        ClassSlots.sessionStart(session) < range.end &&
            ClassSlots.sessionEnd(session) > range.start

    /**
     * 目标区间内没有任何课程才算连续空闲。
     * 超出教学楼开放时间（08:00—22:30）的区间不认为可用，避免把闭馆时间算进空闲时长。
     */
    fun isContinuousFree(
        sessions: List<CourseSession>,
        range: TimeRange
    ): Boolean {
        if (range.start < ClassSlots.dayStart || range.end > ClassSlots.dayEnd) return false
        return sessions.none { overlaps(it, range) }
    }
}
