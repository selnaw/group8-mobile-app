package com.group8.campusspace.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BusyLevelTest {

    @Test
    fun mapsQueueCountToBusyLevel() {
        assertEquals(BusyLevel.IDLE, BusyLevel.fromQueue(0))
        assertEquals(BusyLevel.IDLE, BusyLevel.fromQueue(4))
        assertEquals(BusyLevel.NORMAL, BusyLevel.fromQueue(5))
        assertEquals(BusyLevel.NORMAL, BusyLevel.fromQueue(12))
        assertEquals(BusyLevel.BUSY, BusyLevel.fromQueue(13))
    }
}
