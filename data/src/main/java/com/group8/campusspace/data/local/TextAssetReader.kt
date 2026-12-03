package com.group8.campusspace.data.local

/**
 * 读取文本资源的抽象，Android 侧用 AssetManager 实现，测试可传入内存字符串。
 */
fun interface TextAssetReader {
    suspend fun read(fileName: String): String
}
