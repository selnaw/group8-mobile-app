package com.group8.campusspace.ui.heatmap.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.group8.campusspace.R
import com.group8.campusspace.domain.model.RoomAvailability
import com.group8.campusspace.ui.common.formatHm
import com.group8.campusspace.ui.style.rememberGlassStyle
import com.group8.campusspace.ui.theme.occupancyColor
import com.group8.campusspace.domain.model.OccupancyLevel

/** 热力图网格里的一间教室：空闲的用绿玻璃，上课中的保持中性玻璃 + 红色状态字。 */
@Composable
fun RoomGridCell(
    availability: RoomAvailability,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = rememberGlassStyle()
    val isFree = availability.isFreeNow
    val statusColor = occupancyColor(
        if (isFree) OccupancyLevel.FREE else OccupancyLevel.BUSY
    )
    // 深色下整块翠绿太重，改成半透明绿给玻璃上色；浅色保持实色更干净
    val container = if (isFree && style.dark) style.freeFill.copy(alpha = 0.55f) else if (isFree) style.freeFill else style.cardFill

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.36f),
        shape = RoundedCornerShape(18.dp),
        color = container,
        border = BorderStroke(1.dp, style.cardBorder),
        shadowElevation = if (isFree) 6.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onClick)
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = availability.room.roomNo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = style.title
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .size(8.dp)
                        .background(statusColor, CircleShape)
                )
            }

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = stringResource(
                            if (isFree) R.string.status_free_now else R.string.status_in_class
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (isFree) {
                        stringResource(
                            R.string.free_until_format,
                            availability.freeUntil.formatHm()
                        )
                    } else {
                        stringResource(
                            R.string.occupied_until_format,
                            availability.freeUntil.formatHm()
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = style.subtitle
                )
            }
        }
    }
}

