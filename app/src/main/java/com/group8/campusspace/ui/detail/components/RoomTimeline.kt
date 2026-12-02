package com.group8.campusspace.ui.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.time.ClassSlots
import com.group8.campusspace.ui.theme.freeContainerColor

/**
 * 12 节次时间轴：浅绿表示空闲，surfaceVariant 表示有课，当前节次加主色描边。
 */
@Composable
fun RoomTimeline(
    sessions: List<CourseSession>,
    dayOfWeek: Int,
    currentSlotIndex: Int?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        ClassSlots.slots.forEach { slot ->
            val occupied = sessions.any {
                ClassSlots.isOccupiedAt(it, slot.index, dayOfWeek)
            }
            val shape = RoundedCornerShape(4.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(
                        if (occupied) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            freeContainerColor()
                        }
                    )
                    .then(
                        if (slot.index == currentSlotIndex) {
                            Modifier.border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = shape
                            )
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}
