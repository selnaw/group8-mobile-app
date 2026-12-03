package com.group8.campusspace.domain.algorithm

import com.group8.campusspace.domain.model.Equipment
import com.group8.campusspace.domain.model.RoomCard
import com.group8.campusspace.domain.model.RoomFilters
import java.time.Duration
import java.time.LocalTime
import kotlin.math.abs

/**
 * 首页排序：距离 + 容量匹配 + 设备匹配 + 空闲时长，加权求和。
 * 权重集中在此处，报告与答辩可以直接引用这四个常量。
 */
object RoomRanker {

    const val DISTANCE_WEIGHT = 0.4f
    const val CAPACITY_WEIGHT = 0.2f
    const val EQUIPMENT_WEIGHT = 0.2f
    const val FREE_TIME_WEIGHT = 0.2f

    /** 校园内步行距离上限，用于把米数归一化到 0—1。 */
    private const val MAX_DISTANCE_METERS = 2000f

    /** 教学楼开放时长 08:00—22:30，共 870 分钟。 */
    private const val DAY_MINUTES = 870f

    fun rank(
        cards: List<RoomCard>,
        filters: RoomFilters,
        now: LocalTime
    ): List<RoomCard> = cards.sortedWith(
        compareByDescending<RoomCard> { score(it, filters, now) }
            .thenBy { it.distanceMeters }
            .thenBy { it.buildingName }
            .thenBy { it.roomNo }
    )

    fun score(card: RoomCard, filters: RoomFilters, now: LocalTime): Float =
        DISTANCE_WEIGHT * distanceScore(card.distanceMeters) +
            CAPACITY_WEIGHT * capacityScore(card.capacity, filters.targetCapacity) +
            EQUIPMENT_WEIGHT * equipmentScore(card.equipment, filters.requiredEquipment) +
            FREE_TIME_WEIGHT * freeTimeScore(card.freeUntil, now)

    private fun distanceScore(distanceMeters: Int): Float =
        (1f - distanceMeters / MAX_DISTANCE_METERS).coerceIn(0f, 1f)

    private fun capacityScore(capacity: Int, targetCapacity: Int?): Float {
        if (targetCapacity == null || targetCapacity <= 0) return 1f
        return (1f - abs(capacity - targetCapacity).toFloat() / targetCapacity)
            .coerceIn(0f, 1f)
    }

    private fun equipmentScore(
        equipment: List<Equipment>,
        required: Set<Equipment>
    ): Float =
        if (required.isEmpty()) 1f
        else required.count { it in equipment }.toFloat() / required.size

    private fun freeTimeScore(freeUntil: LocalTime, now: LocalTime): Float {
        val minutes = Duration.between(now, freeUntil).toMinutes().coerceAtLeast(0)
        return (minutes / DAY_MINUTES).coerceIn(0f, 1f)
    }
}
