package com.group8.campusspace.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.time.LocalTime
import kotlinx.coroutines.delay

/** 按固定间隔刷新的当前时间，用于时间轴指针。 */
@Composable
fun rememberCurrentTime(refreshMillis: Long = 30_000L): LocalTime {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(refreshMillis) {
        while (true) {
            delay(refreshMillis)
            now = LocalTime.now()
        }
    }
    return now
}
