package com.group8.campusspace.domain.usecase

import com.group8.campusspace.domain.model.HourlyLoad
import com.group8.campusspace.domain.model.QuietSlot

/**
 * 统计推断：从小时排队趋势中找出平均排队最少的时段。
 * 以相邻若干小时为窗口滑动，按平均排队人数升序返回前 [limit] 个低峰时段。
 */
class RecommendQuietSlotsUseCase(
    private val windowHours: Int = 2,
    private val limit: Int = 2
) {
    operator fun invoke(trend: List<HourlyLoad>): List<QuietSlot> {
        if (trend.size < windowHours) return emptyList()
        val candidates = mutableListOf<QuietSlot>()
        for (index in 0..trend.size - windowHours) {
            val window = trend.subList(index, index + windowHours)
            candidates += QuietSlot(
                startHour = window.first().hour,
                endHour = window.last().hour + 1,
                averageQueue = window.sumOf { it.queueCount } / window.size
            )
        }
        return candidates
            .sortedWith(compareBy<QuietSlot> { it.averageQueue }.thenBy { it.startHour })
            .take(limit)
    }
}
