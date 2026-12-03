package com.group8.campusspace.data.local

import com.group8.campusspace.data.local.dto.BuildingDto
import com.group8.campusspace.data.local.dto.ClassroomDto
import com.group8.campusspace.data.local.dto.SessionDto

/**
 * 数据源统一接口。
 * MockAssetDataSource 读 assets，后续 RemoteRoomDataSource 接教务系统，两者可互换。
 */
interface RoomDataSource {

    suspend fun loadBuildings(): List<BuildingDto>

    suspend fun loadClassrooms(): List<ClassroomDto>

    suspend fun loadSessions(): List<SessionDto>
}
