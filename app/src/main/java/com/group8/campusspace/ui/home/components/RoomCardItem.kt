package com.group8.campusspace.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Window
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.group8.campusspace.R
import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.model.Equipment
import com.group8.campusspace.domain.model.RoomCard
import com.group8.campusspace.domain.model.TimeRange
import com.group8.campusspace.ui.common.formatHm
import com.group8.campusspace.ui.common.icon
import com.group8.campusspace.ui.common.label
import com.group8.campusspace.ui.style.GlassChip
import com.group8.campusspace.ui.style.rememberGlassStyle
import java.time.LocalTime

/**
 * 首页教室卡片（玻璃质感版）：左侧渐变教室号徽章，右侧楼栋楼层 + 图标胶囊，
 * 第二行是"能坐到几点"绿色胶囊 + 推荐理由，底部一条 8:00–22:30 占用条。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomCardItem(
    room: RoomCard,
    modifier: Modifier = Modifier,
    sessions: List<CourseSession> = emptyList(),
    window: TimeRange? = null,
    now: LocalTime? = null
) {
    val style = rememberGlassStyle()
    val badgeShape = RoundedCornerShape(16.dp)
    val pillShape = RoundedCornerShape(10.dp)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = style.cardFill,
        border = androidx.compose.foundation.BorderStroke(1.dp, style.cardBorder),
        shadowElevation = style.cardShadow
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(style.badgeBrush, badgeShape)
                        .border(1.dp, style.badgeBorder, badgeShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = room.roomNo,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = style.badgeText
                    )
                }

                Spacer(Modifier.width(12.dp))

                // 楼栋楼层和距离同一行，设备胶囊紧跟其下，徽章垂直居中，不会留出空洞
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(
                                R.string.room_building_floor_format,
                                room.buildingName,
                                room.floor
                            ),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = style.title,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.Place,
                            contentDescription = null,
                            tint = style.subtitle,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = stringResource(
                                R.string.home_distance_format,
                                room.distanceMeters
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = style.subtitle
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        GlassChip(
                            icon = Icons.Outlined.People,
                            text = stringResource(R.string.home_capacity_format, room.capacity)
                        )
                        room.equipment.take(4).forEach { equipment ->
                            GlassChip(
                                icon = equipment.icon(),
                                text = equipment.label()
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .background(style.freeFill, pillShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = style.freeText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            R.string.home_free_until_format,
                            room.freeUntil.formatHm()
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = style.freeText
                    )
                }

                Spacer(Modifier.weight(1f))

                Text(
                    text = room.recommendReason.substringAfter(" · ", room.recommendReason),
                    style = MaterialTheme.typography.bodySmall,
                    color = style.reasonText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = style.reasonText,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column {
                RoomTimelineBand(sessions = sessions, window = window, now = now)
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "08:00",
                        style = MaterialTheme.typography.labelSmall,
                        color = style.subtitle
                    )
                    Text(
                        text = "22:30",
                        style = MaterialTheme.typography.labelSmall,
                        color = style.subtitle
                    )
                }
            }
        }
    }
}

