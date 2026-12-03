package com.group8.campusspace.domain.time

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeekRangeParserTest {

    @Test
    fun `连续周次解析`() {
        val range = WeekRangeParser.parse("1-16")
        assertTrue(range.contains(1))
        assertTrue(range.contains(16))
        assertFalse(range.contains(0))
        assertFalse(range.contains(17))
    }

    @Test
    fun `单周课程只匹配奇数周`() {
        val range = WeekRangeParser.parse("1-16/odd")
        assertTrue(range.contains(1))
        assertTrue(range.contains(15))
        assertFalse(range.contains(2))
    }

    @Test
    fun `双周课程只匹配偶数周`() {
        val range = WeekRangeParser.parse("1-16/even")
        assertTrue(range.contains(2))
        assertTrue(range.contains(16))
        assertFalse(range.contains(1))
        assertFalse(range.contains(15))
    }

    @Test
    fun `不连续的周次区间`() {
        val range = WeekRangeParser.parse("1-8,10-16")
        assertTrue(range.contains(8))
        assertFalse(range.contains(9))
        assertTrue(range.contains(10))
    }

    @Test
    fun `单个周次`() {
        val range = WeekRangeParser.parse("3")
        assertTrue(range.contains(3))
        assertFalse(range.contains(4))
    }

    @Test
    fun `空字符串和非法区间不匹配任何周`() {
        assertFalse(WeekRangeParser.parse("").contains(1))
        assertFalse(WeekRangeParser.parse("5-2").contains(3))
        assertFalse(WeekRangeParser.parse("abc").contains(1))
    }
}
