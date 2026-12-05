package com.group8.campusspace.data.repository

import com.group8.campusspace.data.local.MockCampusDataSource
import com.group8.campusspace.data.session.SessionStore
import com.group8.campusspace.domain.model.CampusSnapshot
import com.group8.campusspace.domain.model.StoreDetail
import com.group8.campusspace.domain.model.User
import com.group8.campusspace.domain.repository.CampusRepository
import com.group8.campusspace.domain.repository.LoginResult
import com.group8.campusspace.domain.usecase.RecommendQuietSlotsUseCase
import java.time.LocalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * [CampusRepository] 的本地演示实现。
 * 用一个共享的 StateFlow 每分钟刷新数据，保证各页面看到同一份实时状态。
 */
class CampusRepositoryImpl(
    private val dataSource: MockCampusDataSource,
    private val session: SessionStore,
    private val recommendQuietSlots: RecommendQuietSlotsUseCase = RecommendQuietSlotsUseCase()
) : CampusRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val snapshot: StateFlow<CampusSnapshot> = flow {
        while (true) {
            emit(dataSource.snapshot())
            delay(REFRESH_INTERVAL_MILLIS)
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = dataSource.snapshot()
    )

    override fun observeUser(): Flow<User?> = session.user

    override suspend fun login(studentId: String, name: String): LoginResult {
        if (studentId.isBlank() || name.isBlank()) return LoginResult.InvalidInput
        val user = session.verify(studentId, name) ?: return LoginResult.InvalidCredentials
        session.signIn(user)
        return LoginResult.Success(user)
    }

    override suspend fun logout() {
        session.signOut()
    }

    override fun observeSnapshot(): Flow<CampusSnapshot> = snapshot

    override fun observeStoreDetail(storeId: String): Flow<StoreDetail> =
        snapshot.map { snap ->
            val store = snap.canteenStores.firstOrNull { it.id == storeId }
                ?: snap.canteenStores.first()
            val trend = dataSource.hourlyTrend(store.id)
            StoreDetail(
                store = store,
                hourlyTrend = trend,
                quietSlots = recommendQuietSlots(trend)
            )
        }

    private companion object {
        const val REFRESH_INTERVAL_MILLIS = 60_000L
    }
}
