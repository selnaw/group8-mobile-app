package com.group8.campusspace.ui.style

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 背景上的一团柔光：位置与半径都用屏幕宽高的比例表示，换分辨率也不会跑偏。 */
@Immutable
data class GlassBlob(
    val color: Color,
    val dx: Float,
    val dy: Float,
    val radius: Float,
    val alpha: Float = 1f
)

/**
 * 首页专属视觉 token（浅色/深色两套同结构）。
 * 只作用于 B 的首页，不去动 C 的主题文件，避免合并时互相打脸。
 */
@Immutable
data class CampusGlassStyle(
    val dark: Boolean,
    val bgBase: Color,
    val blobs: List<GlassBlob>,
    val title: Color,
    val subtitle: Color,
    val iconTint: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val legendFill: Color,
    val cardFill: Color,
    val cardBorder: Color,
    val cardShadow: Dp,
    val filterFill: Color,
    val filterBorder: Color,
    val filterSelectedBrush: Brush,
    val filterGlow: Color,
    val filterSelectedText: Color,
    val filterText: Color,
    val badgeBrush: Brush,
    val badgeBorder: Color,
    val badgeText: Color,
    val chipFill: Color,
    val chipBorder: Color,
    val chipText: Color,
    val freeFill: Color,
    val freeText: Color,
    val reasonText: Color,
    val track: Color,
    val busy: Color,
    val highlightBrush: Brush,
    val nowMarker: Color,
    val legendText: Color
)

private val LightGlassStyle = CampusGlassStyle(
    dark = false,
    bgBase = Color(0xFFF0F3FB),
    blobs = listOf(
        GlassBlob(Color(0xFFB9D5FF), -0.10f, 0.01f, 0.80f, 0.85f),
        GlassBlob(Color(0xFFD8C6FF), 0.98f, 0.22f, 0.78f, 0.80f),
        GlassBlob(Color(0xFFFFD6E9), 0.05f, 0.58f, 0.60f, 0.60f),
        GlassBlob(Color(0xFFC2E4FF), 0.88f, 0.86f, 0.70f, 0.65f)
    ),
    title = Color(0xFF111A2E),
    subtitle = Color(0xFF5B667C),
    iconTint = Color(0xFF4A5568),
    glassFill = Color.White.copy(alpha = 0.58f),
    glassBorder = Color.White.copy(alpha = 0.80f),
    legendFill = Color(0xFFF8FAFF),
    cardFill = Color.White.copy(alpha = 0.84f),
    cardBorder = Color.White.copy(alpha = 0.72f),
    cardShadow = 14.dp,
    filterFill = Color.White.copy(alpha = 0.55f),
    filterBorder = Color.White.copy(alpha = 0.78f),
    filterSelectedBrush = Brush.horizontalGradient(
        listOf(Color(0xFF4B79FF), Color(0xFF8B5CF6))
    ),
    filterGlow = Color(0xFF6E6BF5),
    filterSelectedText = Color.White,
    filterText = Color(0xFF4C566B),
    badgeBrush = Brush.verticalGradient(
        listOf(Color(0xFFDDEBFF), Color(0xFFC4D9FF))
    ),
    badgeBorder = Color.White.copy(alpha = 0.90f),
    badgeText = Color(0xFF1B4FD8),
    chipFill = Color.White.copy(alpha = 0.55f),
    chipBorder = Color.White.copy(alpha = 0.65f),
    chipText = Color(0xFF4E5A72),
    freeFill = Color(0xFFE2F8E8),
    freeText = Color(0xFF12813F),
    reasonText = Color(0xFF2563EB),
    track = Color(0xFFE3E7F0),
    busy = Color(0xFFB6BCC9),
    highlightBrush = Brush.horizontalGradient(
        listOf(Color(0xFF4C7EF3), Color(0xFF6C6CF5))
    ),
    nowMarker = Color(0xFF3B6FF0),
    legendText = Color(0xFF3D4761)
)

private val DarkGlassStyle = CampusGlassStyle(
    dark = true,
    bgBase = Color(0xFF070D20),
    blobs = listOf(
        GlassBlob(Color(0xFF19D6A8), 0.42f, -0.03f, 0.78f, 0.45f),
        GlassBlob(Color(0xFF2F6BFF), -0.18f, 0.14f, 0.85f, 0.42f),
        GlassBlob(Color(0xFF8B3DFF), 1.05f, 0.40f, 0.82f, 0.48f),
        GlassBlob(Color(0xFF1E9BFF), 0.18f, 0.95f, 0.75f, 0.32f)
    ),
    title = Color(0xFFF2F6FF),
    subtitle = Color(0xFF9AA6C2),
    iconTint = Color(0xFFC4CEE8),
    glassFill = Color.White.copy(alpha = 0.07f),
    glassBorder = Color.White.copy(alpha = 0.13f),
    legendFill = Color(0xFF101728),
    cardFill = Color.White.copy(alpha = 0.055f),
    cardBorder = Color.White.copy(alpha = 0.11f),
    cardShadow = 0.dp,
    filterFill = Color.White.copy(alpha = 0.05f),
    filterBorder = Color.White.copy(alpha = 0.10f),
    filterSelectedBrush = Brush.horizontalGradient(
        listOf(Color(0xFF3B6BFF), Color(0xFFA855F7))
    ),
    filterGlow = Color(0xFF6D6BFF),
    filterSelectedText = Color.White,
    filterText = Color(0xFF97A3BF),
    badgeBrush = Brush.verticalGradient(
        listOf(Color(0xFF173066), Color(0xFF26408F))
    ),
    badgeBorder = Color(0xFF5B8CFF).copy(alpha = 0.55f),
    badgeText = Color(0xFFDCE9FF),
    chipFill = Color.White.copy(alpha = 0.07f),
    chipBorder = Color.White.copy(alpha = 0.10f),
    chipText = Color(0xFFAEB9D2),
    freeFill = Color(0xFF123B27),
    freeText = Color(0xFF6FE3A0),
    reasonText = Color(0xFF8FB6FF),
    track = Color.White.copy(alpha = 0.08f),
    busy = Color(0xFF5A6478),
    highlightBrush = Brush.horizontalGradient(
        listOf(Color(0xFF5B8CFF), Color(0xFFA78BFA))
    ),
    nowMarker = Color(0xFFBBD2FF),
    legendText = Color(0xFFB7C2DA)
)

@Composable
fun rememberGlassStyle(): CampusGlassStyle = if (isSystemInDarkTheme()) DarkGlassStyle else LightGlassStyle

/** 铺满整页的极光/柔光背景：底色 + 若干团径向光斑，一次画完，列表滚动时不重绘。 */
@Composable
fun CampusGlassBackground(style: CampusGlassStyle, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = style.bgBase)
        style.blobs.forEach { blob ->
            val radius = size.width * blob.radius
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blob.color.copy(alpha = blob.alpha), Color.Transparent),
                    center = Offset(size.width * blob.dx, size.height * blob.dy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(size.width * blob.dx, size.height * blob.dy)
            )
        }
    }
}




