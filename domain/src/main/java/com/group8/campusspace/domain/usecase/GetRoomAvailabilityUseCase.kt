package com.group8.campusspace.domain.usecase

import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.model.RoomAvailability
import com.group8.campusspace.domain.time.ClassSlots
import java.time.LocalDate
import java.time.LocalTime

/** 查询某栋楼某一层的所有教室实时状态，供热力图第二级使用。 */
class GetRoomAvailabilityUseCase(
    private val repository: RoomRepository
) {

    suspend operator fun invoke(
        buildingId: String,
        floor: Int,
        time: LocalTime = LocalTime.now(),
        dayOfWeek: Int = LocalDate.now().dayOfWeek.value
    ): List<RoomAvailability> {
        val sessionsByRoom = repository.getSessionsForDay(dayOfWeek)
            .groupBy { it.classroomId }

        return repository.getClassrooms()
            .filter { it.buildingId == buildingId && it.floor == floor }
            .map { room ->
                val sessions = sessionsByRoom[room.id].orEmpty()
                val next = ClassSlots.nextSession(sessions, dayOfWeek, time)
                RoomAvailability(
                    room = room,
                    isFreeNow = sessions.none { ClassSlots.isActive(it, dayOfWeek, time) },
                    freeUntil = ClassSlots.freeUntil(sessions, dayOfWeek, time),
                    nextCourseTime = next?.let { ClassSlots.sessionStart(it) }
                )
            }
            .sortedWith(
                compareByDescending<RoomAvailability> { it.isFreeNow }
                    .thenBy { it.room.roomNo }
            )
    }
}
