package com.group8.campusspace.platform

import android.content.Context
import com.group8.campusspace.data.local.TextAssetReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Android 侧的 TextAssetReader 实现，把 assets 读取放在 IO 线程。 */
class AndroidTextAssetReader(context: Context) : TextAssetReader {

    private val assets = context.applicationContext.assets

    override suspend fun read(fileName: String): String = withContext(Dispatchers.IO) {
        assets.open(fileName).bufferedReader().use { it.readText() }
    }
}
