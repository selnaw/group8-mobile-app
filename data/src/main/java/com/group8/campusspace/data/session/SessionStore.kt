package com.group8.campusspace.data.session

import com.group8.campusspace.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 演示用账号体系：学号 + 姓名匹配即登录成功。
 * 姓名同时支持拼音别名（如 zhangsan），方便模拟器只有英文键盘时输入。
 * 真实项目可替换为后台接口，不影响上层逻辑。
 */
class SessionStore {

    private data class DemoAccount(val name: String, val aliases: Set<String>)

    private val accounts = mapOf(
        "20230001" to DemoAccount("张三", setOf("zhangsan", "zs")),
        "20230002" to DemoAccount("李四", setOf("lisi", "ls")),
        "20230003" to DemoAccount("王五", setOf("wangwu", "ww"))
    )

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    fun verify(studentId: String, name: String): User? {
        val account = accounts[studentId.trim()] ?: return null
        val input = name.trim().lowercase().replace(" ", "")
        val matched = input == account.name || input in account.aliases
        return if (matched) User(studentId.trim(), account.name) else null
    }

    fun signIn(user: User) {
        _user.value = user
    }

    fun signOut() {
        _user.value = null
    }
}
