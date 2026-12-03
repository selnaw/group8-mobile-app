package com.group8.campusspace.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class OccupancyLevelTest {

    @Test
    fun `50 percent and above is free`() {
        assertEquals(OccupancyLevel.FREE, OccupancyLevel.fromRate(0.5f))
        assertEquals(OccupancyLevel.FREE, OccupancyLevel.fromRate(1f))
    }

    @Test
    fun `20 to 49 percent is normal`() {
        assertEquals(OccupancyLevel.NORMAL, OccupancyLevel.fromRate(0.2f))
        assertEquals(OccupancyLevel.NORMAL, OccupancyLevel.fromRate(0.49f))
    }

    @Test
    fun `below 20 percent is busy`() {
        assertEquals(OccupancyLevel.BUSY, OccupancyLevel.fromRate(0.19f))
        assertEquals(OccupancyLevel.BUSY, OccupancyLevel.fromRate(0f))
    }
}
