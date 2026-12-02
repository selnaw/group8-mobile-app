package com.group8.campusspace.domain.usecase

import com.group8.campusspace.data.repository.RoomRepository
import com.group8.campusspace.domain.model.RoomCard
import com.group8.campusspace.domain.model.RoomDetail
import com.group8.campusspace.domain.time.ClassSlots
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** 组装教室详情：当天课程、可自习截止时间、推荐理由。 */
class GetRoomDetailUseCase(
    private val repository: RoomRepository
) {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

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

        val reason = buildString {
            append("离你约 ")
            append(classroom.distanceMeters)
            append(" 米 · ")
            if (nextStart == null) {
                append("今天剩余时间无课")
            } else {
                append("下一节课 ")
                append(nextStart.format(timeFormatter))
            }
        }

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
