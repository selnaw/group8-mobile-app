package com.group8.campusspace.data.local

import com.group8.campusspace.data.local.dto.BuildingDto
import com.group8.campusspace.data.local.dto.BuildingsFile
import com.group8.campusspace.data.local.dto.ClassroomDto
import com.group8.campusspace.data.local.dto.ClassroomsFile
import com.group8.campusspace.data.local.dto.SessionDto
import com.group8.campusspace.data.local.dto.SessionsFile
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/**
 * 从 assets/mock 读取课程项目用的模拟数据。
 * 数据随 APK 打包，断网也能读取，满足 P0 的离线要求。
 */
class MockAssetDataSource(
    private val reader: TextAssetReader,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : RoomDataSource {

    override suspend fun loadBuildings(): List<BuildingDto> =
        read(BuildingsFile.serializer(), BUILDINGS_FILE).buildings

    override suspend fun loadClassrooms(): List<ClassroomDto> =
        read(ClassroomsFile.serializer(), CLASSROOMS_FILE).classrooms

    override suspend fun loadSessions(): List<SessionDto> =
        read(SessionsFile.serializer(), SESSIONS_FILE).sessions

    private suspend fun <T> read(
        serializer: DeserializationStrategy<T>,
        fileName: String
    ): T = json.decodeFromString(serializer, reader.read(fileName))

    private companion object {
        const val BUILDINGS_FILE = "mock/buildings.json"
        const val CLASSROOMS_FILE = "mock/classrooms.json"
        const val SESSIONS_FILE = "mock/sessions.json"
    }
}
