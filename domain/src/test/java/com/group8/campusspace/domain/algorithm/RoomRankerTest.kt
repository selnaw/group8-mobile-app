package com.group8.campusspace.domain.algorithm

import com.group8.campusspace.domain.model.Equipment
import com.group8.campusspace.domain.model.RoomCard
import com.group8.campusspace.domain.model.RoomFilters
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class RoomRankerTest {

    private val now = LocalTime.of(10, 0)

    @Test
    fun `同等条件下距离更近的教室排在前面`() {
        val far = card(id = "far", distanceMeters = 300)
        val near = card(id = "near", distanceMeters = 100)

        val ranked = RoomRanker.rank(listOf(far, near), RoomFilters(), now)

        assertEquals(listOf("near", "far"), ranked.map { it.roomId })
    }

    @Test
    fun `容量更接近目标人数的教室排在前面`() {
        val fit = card(id = "fit", capacity = 40)
        val tooLarge = card(id = "large", capacity = 120)

        val ranked = RoomRanker.rank(
            listOf(tooLarge, fit),
            RoomFilters(targetCapacity = 40),
            now
        )

        assertEquals(listOf("fit", "large"), ranked.map { it.roomId })
    }

    @Test
    fun `设备命中的教室排在前面`() {
        val full = card(id = "full", equipment = listOf(Equipment.SOCKET, Equipment.PROJECTOR))
        val partial = card(id = "partial", equipment = listOf(Equipment.SOCKET))

        val ranked = RoomRanker.rank(
            listOf(partial, full),
            RoomFilters(requiredEquipment = setOf(Equipment.SOCKET, Equipment.PROJECTOR)),
            now
        )

        assertEquals(listOf("full", "partial"), ranked.map { it.roomId })
    }

    @Test
    fun `空闲时间更长的教室排在前面`() {
        val short = card(id = "short", freeUntil = LocalTime.of(12, 0))
        val long = card(id = "long", freeUntil = LocalTime.of(18, 0))

        val ranked = RoomRanker.rank(listOf(short, long), RoomFilters(), now)

        assertEquals(listOf("long", "short"), ranked.map { it.roomId })
    }

    private fun card(
        id: String,
        distanceMeters: Int = 100,
        capacity: Int = 40,
        equipment: List<Equipment> = listOf(Equipment.SOCKET),
        freeUntil: LocalTime = LocalTime.of(18, 0)
    ): RoomCard = RoomCard(
        roomId = id,
        buildingId = "b1",
        buildingName = "明德楼",
        roomNo = id,
        floor = 1,
        capacity = capacity,
        equipment = equipment,
        distanceMeters = distanceMeters,
        freeUntil = freeUntil,
        nextCourseTime = null,
        recommendReason = "",
        isFavorite = false
    )
}
