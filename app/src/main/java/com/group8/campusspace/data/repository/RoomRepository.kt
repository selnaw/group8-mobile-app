package com.group8.campusspace.data.repository

import com.group8.campusspace.domain.model.Building
import com.group8.campusspace.domain.model.Classroom
import com.group8.campusspace.domain.model.CourseSession

/**
 * 教室数据仓库接口。
 * 当前由 MockRoomRepository 实现，后续由 A 替换为 Room / 远程数据源实现。
 */
interface RoomRepository {

    suspend fun getBuildings(): List<Building>

    suspend fun getClassrooms(): List<Classroom>

    suspend fun getSessions(classroomId: String, dayOfWeek: Int): List<CourseSession>

    suspend fun getClassroom(roomId: String): Classroom?
}
