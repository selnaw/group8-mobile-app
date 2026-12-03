package com.group8.campusspace.ui.detail.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.time.ClassSlots
import com.group8.campusspace.ui.style.rememberGlassStyle
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/**
 * 按真实时间比例绘制 08:00—22:30 的占用时间轴。
 * 灰块 = 有课，蓝紫渐变竖线 + 圆点 = 此刻，剩余部分就是空着的。
 */
@Composable
fun RoomTimeline(
    sessions: List<CourseSession>,
    dayOfWeek: Int,
    now: LocalTime,
    modifier: Modifier = Modifier
) {
    val style = rememberGlassStyle()
    val totalMinutes = ChronoUnit.MINUTES
        .between(ClassSlots.dayStart, ClassSlots.dayEnd)
        .toFloat()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
    ) {
        val trackHeight = 10.dp.toPx()
        val trackTop = (size.height - trackHeight) / 2f
        val trackRadius = CornerRadius(trackHeight / 2, trackHeight / 2)

        drawRoundRect(
            color = style.track,
            topLeft = Offset(0f, trackTop),
            size = Size(size.width, trackHeight),
            cornerRadius = trackRadius
        )

        sessions
            .filter { it.dayOfWeek == dayOfWeek }
            .forEach { session ->
                val start = minutesFromDayStart(ClassSlots.sessionStart(session))
                val end = minutesFromDayStart(ClassSlots.sessionEnd(session))
                val left = size.width * (start / totalMinutes)
                val right = size.width * (end / totalMinutes)
                if (right > left) {
                    drawRoundRect(
                        color = style.busy,
                        topLeft = Offset(left, trackTop),
                        size = Size(right - left, trackHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }

        val nowMinutes = minutesFromDayStart(now)
        if (nowMinutes in 0f..totalMinutes) {
            val x = size.width * (nowMinutes / totalMinutes)
            drawLine(
                color = style.nowMarker,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 2.dp.toPx()
            )
            drawCircle(
                color = style.nowMarker,
                radius = 3.dp.toPx(),
                center = Offset(x, 3.dp.toPx())
            )
        }
    }
}

private fun minutesFromDayStart(time: LocalTime): Float =
    ChronoUnit.MINUTES.between(ClassSlots.dayStart, time).toFloat()
