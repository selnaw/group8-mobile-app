package com.group8.campusspace.data.local

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 教学周换算。接入真实教务系统后，开学日期与教学周应由接口或配置提供。
 */
object AcademicCalendar {

    /** 2026 秋季学期第一周的周一，演示阶段固定。 */
    val SEMESTER_START: LocalDate = LocalDate.of(2026, 9, 7)

    fun weekOf(date: LocalDate): Int {
        // 开学前不属于任何教学周，直接返回 0 让数据层过滤掉全部课程
        if (date.isBefore(SEMESTER_START)) return 0
        return ChronoUnit.WEEKS.between(SEMESTER_START, date).toInt() + 1
    }
}
