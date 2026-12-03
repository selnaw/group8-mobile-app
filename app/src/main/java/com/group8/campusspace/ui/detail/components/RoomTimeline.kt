package com.group8.campusspace.ui.detail.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.time.ClassSlots
import com.group8.campusspace.ui.theme.freeContainerColor
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/**
 * 按真实时间比例绘制 08:00—22:30 的占用时间轴。
 * 浅绿为空闲，灰蓝为有课，主色竖线为当前时间。
 */
@Composable
fun RoomTimeline(
    sessions: List<CourseSession>,
    dayOfWeek: Int,
    now: LocalTime,
    modifier: Modifier = Modifier
) {
    val freeColor = freeContainerColor()
    val busyColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val pointerColor = MaterialTheme.colorScheme.primary
    val totalMinutes = ChronoUnit.MINUTES
        .between(ClassSlots.dayStart, ClassSlots.dayEnd)
        .toFloat()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
    ) {
        val trackRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        drawRoundRect(color = freeColor, cornerRadius = trackRadius)

        sessions
            .filter { it.dayOfWeek == dayOfWeek }
            .forEach { session ->
                val start = minutesFromDayStart(ClassSlots.sessionStart(session))
                val end = minutesFromDayStart(ClassSlots.sessionEnd(session))
                val left = size.width * (start / totalMinutes)
                val right = size.width * (end / totalMinutes)
                if (right > left) {
                    drawRoundRect(
                        color = busyColor,
                        topLeft = Offset(left, 0f),
                        size = Size(right - left, size.height),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }

        val nowMinutes = minutesFromDayStart(now)
        if (nowMinutes in 0f..totalMinutes) {
            val x = size.width * (nowMinutes / totalMinutes)
            drawLine(
                color = pointerColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

private fun minutesFromDayStart(time: LocalTime): Float =
    ChronoUnit.MINUTES.between(ClassSlots.dayStart, time).toFloat()
