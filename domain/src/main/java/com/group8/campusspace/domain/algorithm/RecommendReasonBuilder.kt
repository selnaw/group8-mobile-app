package com.group8.campusspace.domain.algorithm

import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * F8 推荐理由。格式与 P0 接口清单 3.3 节一致，B 只负责展示。
 */
object RecommendReasonBuilder {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private const val TWO_HOURS_MINUTES = 120L

    fun build(
        distanceMeters: Int,
        isOccupiedNow: Boolean,
        freeUntil: LocalTime,
        nextCourseTime: LocalTime?,
        minutesFree: Long
    ): String = buildString {
        append("离你约 ")
        append(distanceMeters)
        append(" 米 · ")
        append(
            when {
                isOccupiedNow -> "占用至 ${freeUntil.format(timeFormatter)}"
                nextCourseTime == null -> "今天剩余时间无课"
                minutesFree >= TWO_HOURS_MINUTES -> "未来 2 小时无课"
                else -> "下一节课 ${nextCourseTime.format(timeFormatter)}"
            }
        )
    }
}
