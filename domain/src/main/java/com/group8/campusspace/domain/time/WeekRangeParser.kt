package com.group8.campusspace.domain.time

/**
 * 解析教务周次字符串，格式与 P0 接口清单 3.4 节一致：
 * "1-16"、"1-16/odd"、"1-16/even"、"1-8,10-16"、"3"。
 * 解析放在数据层，UI 不接触原始字段。
 */
object WeekRangeParser {

    enum class Parity {
        ALL,
        ODD,
        EVEN;

        fun matches(week: Int): Boolean = when (this) {
            ALL -> true
            ODD -> week % 2 == 1
            EVEN -> week % 2 == 0
        }
    }

    data class WeekRange(
        val ranges: List<IntRange>,
        val parity: Parity
    ) {
        fun contains(week: Int): Boolean =
            week > 0 && parity.matches(week) && ranges.any { week in it }

        companion object {
            val EMPTY = WeekRange(emptyList(), Parity.ALL)
        }
    }

    fun parse(raw: String): WeekRange {
        val parts = raw.trim().split('/')
        val parity = when (parts.getOrNull(1)?.lowercase()) {
            "odd" -> Parity.ODD
            "even" -> Parity.EVEN
            else -> Parity.ALL
        }
        val ranges = parts.first()
            .split(',')
            .mapNotNull { it.toRangeOrNull() }
        return if (ranges.isEmpty()) WeekRange.EMPTY else WeekRange(ranges, parity)
    }

    private fun String.toRangeOrNull(): IntRange? {
        val token = trim()
        if (token.isEmpty()) return null

        val bounds = token.split('-')
        val start = bounds.getOrNull(0)?.toIntOrNull() ?: return null
        val end = bounds.getOrNull(1)?.toIntOrNull() ?: start
        return if (start in 1..60 && end in start..60) start..end else null
    }
}
