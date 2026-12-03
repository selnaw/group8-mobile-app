package com.group8.campusspace.domain.usecase

import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.algorithm.FreeRoomQuery
import com.group8.campusspace.domain.algorithm.RecommendReasonBuilder
import com.group8.campusspace.domain.algorithm.RoomRanker
import com.group8.campusspace.domain.model.RoomCard
import com.group8.campusspace.domain.model.RoomFilters
import com.group8.campusspace.domain.model.TimeRange
import com.group8.campusspace.domain.time.ClassSlots
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

/**
 * F1 首页查询：
 * 1. 过滤出目标区间内连续空闲的教室
 * 2. 生成推荐理由（F8）
 * 3. 按距离、容量、设备、空闲时长排序
 * B 只需传入「现在 / 1 小时 / 2 小时」对应的 TimeRange。
 */
class GetFreeRoomsUseCase(
    private val repository: RoomRepository
) {

    suspend operator fun invoke(
        range: TimeRange,
        filters: RoomFilters = RoomFilters(),
        now: LocalTime = LocalTime.now(),
        dayOfWeek: Int = LocalDate.now().dayOfWeek.value
    ): List<RoomCard> {
        val sessionsByRoom = repository.getSessionsForDay(dayOfWeek)
            .groupBy { it.classroomId }

        val cards = repository.getClassrooms()
            .asSequence()
            .filter { filters.buildingId == null || it.buildingId == filters.buildingId }
            .filter { filters.requiredEquipment.all(it.equipment::contains) }
            .filter { !filters.onlyFavorite || it.id in filters.favoriteRoomIds }
            .mapNotNull { room ->
                val sessions = sessionsByRoom[room.id].orEmpty()
                if (!FreeRoomQuery.isContinuousFree(sessions, range)) return@mapNotNull null

                val freeUntil = ClassSlots.freeUntil(sessions, dayOfWeek, now)
                val nextStart = ClassSlots.nextSession(sessions, dayOfWeek, now)
                    ?.let { ClassSlots.sessionStart(it) }
                val isOccupiedNow = sessions.any { ClassSlots.isActive(it, dayOfWeek, now) }
                val minutesFree = Duration.between(now, freeUntil).toMinutes()

                RoomCard(
                    roomId = room.id,
                    buildingId = room.buildingId,
                    buildingName = room.buildingName,
                    roomNo = room.roomNo,
                    floor = room.floor,
                    capacity = room.capacity,
                    equipment = room.equipment,
                    distanceMeters = room.distanceMeters,
                    freeUntil = freeUntil,
                    nextCourseTime = nextStart,
                    recommendReason = RecommendReasonBuilder.build(
                        distanceMeters = room.distanceMeters,
                        isOccupiedNow = isOccupiedNow,
                        freeUntil = freeUntil,
                        nextCourseTime = nextStart,
                        minutesFree = minutesFree
                    ),
                    isFavorite = room.id in filters.favoriteRoomIds
                )
            }
            .toList()

        return RoomRanker.rank(cards, filters, now)
    }
}
