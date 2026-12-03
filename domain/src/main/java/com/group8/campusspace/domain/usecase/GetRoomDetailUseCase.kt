package com.group8.campusspace.domain.usecase

import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.algorithm.RecommendReasonBuilder
import com.group8.campusspace.domain.model.RoomCard
import com.group8.campusspace.domain.model.RoomDetail
import com.group8.campusspace.domain.time.ClassSlots
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

/** 组装教室详情：当天课程、可自习截止时间、推荐理由。 */
class GetRoomDetailUseCase(
    private val repository: RoomRepository
) {

    suspend operator fun invoke(
        roomId: String,
        time: LocalTime = LocalTime.now(),
        dayOfWeek: Int = LocalDate.now().dayOfWeek.value
    ): RoomDetail? {
        val classroom = repository.getClassroom(roomId) ?: return null
        val sessions = repository.getSessions(roomId, dayOfWeek)
            .sortedBy { it.startSlot }

        val freeUntil = ClassSlots.freeUntil(sessions, dayOfWeek, time)
        val nextSession = ClassSlots.nextSession(sessions, dayOfWeek, time)
        val nextStart = nextSession?.let { ClassSlots.sessionStart(it) }

        val reason = RecommendReasonBuilder.build(
            distanceMeters = classroom.distanceMeters,
            isOccupiedNow = sessions.any { ClassSlots.isActive(it, dayOfWeek, time) },
            freeUntil = freeUntil,
            nextCourseTime = nextStart,
            minutesFree = Duration.between(time, freeUntil).toMinutes()
        )

        val card = RoomCard(
            roomId = classroom.id,
            buildingId = classroom.buildingId,
            buildingName = classroom.buildingName,
            roomNo = classroom.roomNo,
            floor = classroom.floor,
            capacity = classroom.capacity,
            equipment = classroom.equipment,
            distanceMeters = classroom.distanceMeters,
            freeUntil = freeUntil,
            nextCourseTime = nextStart,
            recommendReason = reason,
            isFavorite = false
        )

        return RoomDetail(
            room = card,
            sessions = sessions,
            freeUntil = freeUntil,
            nextCourseTime = nextStart
        )
    }
}
