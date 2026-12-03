package com.group8.campusspace.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.group8.campusspace.ui.home.TimeFilter
import com.group8.campusspace.ui.style.rememberGlassStyle

/**
 * 时间筛选：胶囊分段控件。
 * 未选项直接坐在半透明的胶囊容器上，选中项用蓝→紫渐变实心 + 一层柔光阴影，
 * 这样"现在是哪一档"一眼看得出来，也不用靠描边提示选中态。
 */
@Composable
fun TimeFilterRow(
    selected: TimeFilter,
    onSelect: (TimeFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = rememberGlassStyle()

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = style.filterFill,
        border = BorderStroke(1.dp, style.filterBorder)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            TimeFilter.entries.forEach { filter ->
                val isSelected = selected == filter
                FilterPill(
                    isSelected = isSelected,
                    onClick = { onSelect(filter) }
                ) {
                    Text(
                        text = stringResource(filter.labelRes),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) style.filterSelectedText else style.filterText
                    )
                }
            }
        }
    }
}

/** 选中档用渐变+投影，未选档透明，避免两套胶囊写法重复。 */
@Composable
private fun FilterPill(
    isSelected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val style = rememberGlassStyle()
    if (isSelected) {
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            shadowElevation = 6.dp,
            modifier = Modifier
                .background(style.filterSelectedBrush, CircleShape)
                .clickable(onClick = onClick)
        ) {
            content()
        }
    } else {
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier.clickable(onClick = onClick)
        ) {
            content()
        }
    }
}


