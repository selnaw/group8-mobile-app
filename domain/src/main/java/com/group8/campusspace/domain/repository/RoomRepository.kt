package com.group8.campusspace.domain.repository

import com.group8.campusspace.domain.model.Building
import com.group8.campusspace.domain.model.Classroom
import com.group8.campusspace.domain.model.CourseSession
import java.time.Instant

/**
 * 教室数据仓库接口。
 * 当前由 RoomRepositoryImpl + MockAssetDataSource 实现，
 * 接入真实教务时只需替换 DataSource，上层无需改动。
 */
interface RoomRepository {

    suspend fun getBuildings(): List<Building>

    suspend fun getClassrooms(): List<Classroom>

    suspend fun getSessions(classroomId: String, dayOfWeek: Int): List<CourseSession>

    suspend fun getClassroom(roomId: String): Classroom?

    /** 一次返回某天全部有效课程，首页列表与热力图聚合共用，避免逐间查询。 */
    suspend fun getSessionsForDay(dayOfWeek: Int): List<CourseSession>

    /** 数据实际加载时间，用于页面展示「更新于 HH:mm」。 */
    suspend fun getLastUpdated(): Instant
}
