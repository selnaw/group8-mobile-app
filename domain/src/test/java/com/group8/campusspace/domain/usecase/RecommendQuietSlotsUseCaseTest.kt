package com.group8.campusspace.domain.usecase

import com.group8.campusspace.domain.model.HourlyLoad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendQuietSlotsUseCaseTest {

    private val useCase = RecommendQuietSlotsUseCase()

    @Test
    fun returnsTwoLowestAverageWindows() {
        val trend = listOf(
            HourlyLoad(10, 20),
            HourlyLoad(11, 18),
            HourlyLoad(12, 4),
            HourlyLoad(13, 2),
            HourlyLoad(14, 8),
            HourlyLoad(15, 6)
        )

        val slots = useCase(trend)

        assertEquals(2, slots.size)
        assertEquals(12, slots[0].startHour)
        assertEquals(14, slots[0].endHour)
        assertEquals(3, slots[0].averageQueue)
        assertEquals(13, slots[1].startHour)
        assertEquals(15, slots[1].endHour)
        assertEquals(5, slots[1].averageQueue)
    }

    @Test
    fun returnsEmptyWhenTrendIsShorterThanWindow() {
        val slots = useCase(listOf(HourlyLoad(10, 5)))

        assertTrue(slots.isEmpty())
    }
}
