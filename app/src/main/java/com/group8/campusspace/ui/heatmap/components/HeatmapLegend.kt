package com.group8.campusspace.ui.heatmap.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.group8.campusspace.R
import com.group8.campusspace.domain.model.OccupancyLevel
import com.group8.campusspace.ui.style.rememberGlassStyle
import com.group8.campusspace.ui.theme.occupancyColor

/** 空闲率图例：一枚玻璃胶囊，三色圆点 + 文字，和首页底部图例同一套语言。 */
@Composable
fun HeatmapLegend(modifier: Modifier = Modifier) {
    val style = rememberGlassStyle()

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = style.legendFill,
        border = BorderStroke(1.dp, style.glassBorder),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(OccupancyLevel.FREE, stringResource(R.string.legend_free))
            LegendItem(OccupancyLevel.NORMAL, stringResource(R.string.legend_normal))
            LegendItem(OccupancyLevel.BUSY, stringResource(R.string.legend_busy))
        }
    }
}

@Composable
private fun LegendItem(level: OccupancyLevel, label: String) {
    val style = rememberGlassStyle()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .background(occupancyColor(level), CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = style.legendText
        )
    }
}
