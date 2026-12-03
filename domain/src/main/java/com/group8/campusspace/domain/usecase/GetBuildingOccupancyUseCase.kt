package com.group8.campusspace.domain.usecase

import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.domain.model.BuildingOccupancy
import com.group8.campusspace.domain.time.ClassSlots
import java.time.LocalDate
import java.time.LocalTime

/** 按教学楼聚合当前空闲率，供热力图第一级使用。 */
class GetBuildingOccupancyUseCase(
    private val repository: RoomRepository
) {

    suspend operator fun invoke(
        time: LocalTime = LocalTime.now(),
        dayOfWeek: Int = LocalDate.now().dayOfWeek.value
    ): List<BuildingOccupancy> {
        val buildings = repository.getBuildings()
        val classrooms = repository.getClassrooms()
        val sessionsByRoom = repository.getSessionsForDay(dayOfWeek)
            .groupBy { it.classroomId }
        val updatedAt = repository.getLastUpdated()

        return buildings
            .map { building ->
                val rooms = classrooms.filter { it.buildingId == building.id }
                val freeCount = rooms.count { room ->
                    sessionsByRoom[room.id].orEmpty()
                        .none { ClassSlots.isActive(it, dayOfWeek, time) }
                }
                BuildingOccupancy(
                    buildingId = building.id,
                    buildingName = building.name,
                    freeRate = if (rooms.isEmpty()) 0f else freeCount.toFloat() / rooms.size,
                    freeRoomCount = freeCount,
                    totalRoomCount = rooms.size,
                    lastUpdated = updatedAt
                )
            }
            .sortedByDescending { it.freeRate }
    }
}
