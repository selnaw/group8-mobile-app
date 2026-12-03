package com.group8.campusspace.ui.home.components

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
import com.group8.campusspace.domain.model.TimeRange
import com.group8.campusspace.domain.time.ClassSlots
import com.group8.campusspace.ui.style.rememberGlassStyle
import java.time.Duration
import java.time.LocalTime

/**
 * 卡片底部的迷你占用条：整条 = 08:00—22:30。
 * 灰块 = 这节课有课，蓝紫渐变带 = 你选中的查询区间，圆点竖线 = "此刻"。
 */
@Composable
fun RoomTimelineBand(
    sessions: List<CourseSession>,
    window: TimeRange?,
    now: LocalTime?,
    modifier: Modifier = Modifier
) {
    val style = rememberGlassStyle()
    val dayStart = ClassSlots.dayStart
    val dayEnd = ClassSlots.dayEnd
    val totalSeconds = Duration.between(dayStart, dayEnd).seconds.toFloat().coerceAtLeast(1f)

    fun fraction(time: LocalTime): Float {
        val clamped = when {
            time.isBefore(dayStart) -> dayStart
            time.isAfter(dayEnd) -> dayEnd
            else -> time
        }
        return (Duration.between(dayStart, clamped).seconds / totalSeconds).coerceIn(0f, 1f)
    }

    Canvas(modifier = modifier.fillMaxWidth().height(12.dp)) {
        val h = size.height
        val w = size.width
        val barHeight = 8.dp.toPx()
        val barTop = (h - barHeight) / 2f
        val radius = CornerRadius(barHeight / 2, barHeight / 2)

        drawRoundRect(
            color = style.track,
            topLeft = Offset(0f, barTop),
            size = Size(w, barHeight),
            cornerRadius = radius
        )

        sessions.forEach { session ->
            val x1 = fraction(ClassSlots.sessionStart(session)) * w
            val x2 = fraction(ClassSlots.sessionEnd(session)) * w
            if (x2 > x1) {
                drawRoundRect(
                    color = style.busy,
                    topLeft = Offset(x1, barTop),
                    size = Size(x2 - x1, barHeight),
                    cornerRadius = CornerRadius(
                        ((x2 - x1) / 2).coerceAtMost(barHeight / 2),
                        barHeight / 2
                    )
                )
            }
        }

        if (window != null) {
            val x1 = fraction(window.start) * w
            val x2 = fraction(window.end) * w
            val bandWidth = (x2 - x1).coerceAtLeast(14.dp.toPx())
            drawRoundRect(
                brush = style.highlightBrush,
                topLeft = Offset(x1, barTop),
                size = Size(bandWidth, barHeight),
                cornerRadius = radius
            )
        }

        // 「现在」档的区间只有一分钟，画成带子看不见，所以补一根带圆点的竖线标"此刻"
        if (now != null) {
            val x = fraction(now) * w
            drawLine(
                color = style.nowMarker,
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 2.dp.toPx()
            )
            drawCircle(
                color = style.nowMarker,
                radius = 2.5.dp.toPx(),
                center = Offset(x, 2.5.dp.toPx())
            )
        }
    }
}


