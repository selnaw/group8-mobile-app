package com.group8.campusspace.ui.heatmap.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.group8.campusspace.R
import com.group8.campusspace.domain.model.BuildingOccupancy
import com.group8.campusspace.domain.model.OccupancyLevel
import com.group8.campusspace.ui.style.rememberGlassStyle
import com.group8.campusspace.ui.theme.occupancyColor
import kotlin.math.roundToInt

/** 楼栋空闲率卡片：玻璃底 + 左侧状态色竖条，右侧大号空闲率。 */
@Composable
fun BuildingOccupancyCard(
    building: BuildingOccupancy,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = rememberGlassStyle()
    val level = OccupancyLevel.fromRate(building.freeRate)
    val statusColor = occupancyColor(level)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = style.cardFill,
        border = BorderStroke(1.dp, style.cardBorder),
        shadowElevation = style.cardShadow
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .width(6.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(statusColor)
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = building.buildingName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = style.title
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.rooms_count_format,
                        building.freeRoomCount,
                        building.totalRoomCount
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = style.subtitle
                )
            }
            Text(
                text = stringResource(
                    R.string.free_rate_format,
                    (building.freeRate * 100).roundToInt()
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = style.subtitle,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}
