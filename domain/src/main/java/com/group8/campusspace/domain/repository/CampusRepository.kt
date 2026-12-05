package com.group8.campusspace.domain.repository

import com.group8.campusspace.domain.model.CampusSnapshot
import com.group8.campusspace.domain.model.StoreDetail
import com.group8.campusspace.domain.model.User
import kotlinx.coroutines.flow.Flow

/** 登录结果。 */
sealed interface LoginResult {
    data class Success(val user: User) : LoginResult

    /** 学号与姓名不匹配。 */
    data object InvalidCredentials : LoginResult

    /** 输入不合法（含空值）。 */
    data object InvalidInput : LoginResult
}

/**
 * 校园实时状态仓库：食堂、外带、洗衣房以及“我的”信息。
 * 所有数据通过 Flow 暴露，默认每分钟推送一次新快照。
 */
interface CampusRepository {
    /** 当前登录用户，未登录时发射 null。 */
    fun observeUser(): Flow<User?>

    /** 使用学号 + 姓名登录（演示账号校验）。 */
    suspend fun login(studentId: String, name: String): LoginResult

    /** 退出登录。 */
    suspend fun logout()

    /** 实时数据快照。 */
    fun observeSnapshot(): Flow<CampusSnapshot>

    /** 单个档口详情（含排队趋势与低峰推荐）。 */
    fun observeStoreDetail(storeId: String): Flow<StoreDetail>
}
