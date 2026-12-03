package com.group8.campusspace.domain.model

import java.time.Duration
import java.time.LocalTime

/** 查询区间，左闭右开 [start, end)。 */
data class TimeRange(
    val start: LocalTime,
    val end: LocalTime
) {
    init {
        require(start < end) { "TimeRange.start 必须早于 end" }
    }

    val minutes: Long
        get() = Duration.between(start, end).toMinutes()
}

/** 首页筛选条件，P0 只做教学楼、设备、容量和收藏。 */
data class RoomFilters(
    val buildingId: String? = null,
    val requiredEquipment: Set<Equipment> = emptySet(),
    val targetCapacity: Int? = null,
    val onlyFavorite: Boolean = false,
    val favoriteRoomIds: Set<String> = emptySet()
)
