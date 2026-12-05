package com.group8.campusspace.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 每个档口的配图：图标 + 品牌色调的浅色底。 */
data class StoreVisual(
    val icon: ImageVector,
    val container: Color,
    val content: Color
)

fun storeVisual(storeId: String): StoreVisual = when (storeId) {
    "c1" -> StoreVisual(Icons.Filled.LocalFireDepartment, Color(0xFFFEE2E2), Color(0xFFB91C1C))
    "c2" -> StoreVisual(Icons.Filled.RamenDining, Color(0xFFFEF3C7), Color(0xFFB45309))
    "c3" -> StoreVisual(Icons.Filled.RiceBowl, Color(0xFFDCFCE7), Color(0xFF15803D))
    "c4" -> StoreVisual(Icons.Filled.Eco, Color(0xFFE0F2FE), Color(0xFF0369A1))
    "c5" -> StoreVisual(Icons.Filled.SetMeal, Color(0xFFFFEDD5), Color(0xFFC2410C))
    else -> StoreVisual(Icons.Filled.Restaurant, Color(0xFFDBEAFE), Color(0xFF1D4ED8))
}

/** 档口配图缩略块，列表与详情共用。 */
@Composable
fun StoreThumbnail(
    storeId: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val visual = storeVisual(storeId)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(visual.container),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = visual.icon,
            contentDescription = null,
            tint = visual.content,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}
