package com.group8.campusspace.data.local.dto

import kotlinx.serialization.Serializable

/** assets/mock/buildings.json 的根对象。 */
@Serializable
data class BuildingsFile(
    val version: Int = 1,
    val buildings: List<BuildingDto> = emptyList()
)

@Serializable
data class BuildingDto(
    val id: String,
    val name: String
)

/** assets/mock/classrooms.json 的根对象。 */
@Serializable
data class ClassroomsFile(
    val version: Int = 1,
    val classrooms: List<ClassroomDto> = emptyList()
)

@Serializable
data class ClassroomDto(
    val id: String,
    val buildingId: String,
    val buildingName: String,
    val floor: Int,
    val roomNo: String,
    val capacity: Int,
    val equipment: List<String> = emptyList(),
    val distanceMeters: Int
)

/** assets/mock/sessions.json 的根对象。 */
@Serializable
data class SessionsFile(
    val version: Int = 1,
    val sessions: List<SessionDto> = emptyList()
)

@Serializable
data class SessionDto(
    val classroomId: String,
    val courseName: String,
    val dayOfWeek: Int,
    val startSlot: Int,
    val endSlot: Int,
    val weeks: String = "1-16"
)
