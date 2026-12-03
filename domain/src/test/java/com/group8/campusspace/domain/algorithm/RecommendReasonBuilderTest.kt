package com.group8.campusspace.domain.algorithm

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class RecommendReasonBuilderTest {

    @Test
    fun `正在上课时提示占用结束时间`() {
        val reason = RecommendReasonBuilder.build(
            distanceMeters = 120,
            isOccupiedNow = true,
            freeUntil = LocalTime.of(9, 40),
            nextCourseTime = LocalTime.of(10, 0),
            minutesFree = 0
        )
        assertEquals("离你约 120 米 · 占用至 09:40", reason)
    }

    @Test
    fun `今天没有后续课程时给出最强结论`() {
        val reason = RecommendReasonBuilder.build(
            distanceMeters = 120,
            isOccupiedNow = false,
            freeUntil = LocalTime.of(22, 30),
            nextCourseTime = null,
            minutesFree = 300
        )
        assertEquals("离你约 120 米 · 今天剩余时间无课", reason)
    }

    @Test
    fun `连续空闲超过两小时时提示未来两小时无课`() {
        val reason = RecommendReasonBuilder.build(
            distanceMeters = 120,
            isOccupiedNow = false,
            freeUntil = LocalTime.of(16, 0),
            nextCourseTime = LocalTime.of(16, 0),
            minutesFree = 180
        )
        assertEquals("离你约 120 米 · 未来 2 小时无课", reason)
    }

    @Test
    fun `两小时内有课时提示下一节课时间`() {
        val reason = RecommendReasonBuilder.build(
            distanceMeters = 120,
            isOccupiedNow = false,
            freeUntil = LocalTime.of(13, 30),
            nextCourseTime = LocalTime.of(13, 30),
            minutesFree = 30
        )
        assertEquals("离你约 120 米 · 下一节课 13:30", reason)
    }
}
