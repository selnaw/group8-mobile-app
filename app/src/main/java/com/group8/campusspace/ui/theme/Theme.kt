package com.group8.campusspace.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.group8.campusspace.domain.model.OccupancyLevel

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight
)

private val DarkColors = darkColorScheme(
    primary = PrimaryBlueDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark
)

@Composable
fun CampusSpaceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}

/** 空闲率对应的状态色，深色模式自动提亮。 */
@Composable
fun occupancyColor(level: OccupancyLevel): Color {
    val dark = isSystemInDarkTheme()
    return when (level) {
        OccupancyLevel.FREE -> if (dark) StatusFreeDark else StatusFree
        OccupancyLevel.NORMAL -> if (dark) StatusNormalDark else StatusNormal
        OccupancyLevel.BUSY -> if (dark) StatusBusyDark else StatusBusy
    }
}

@Composable
fun freeContainerColor(): Color = if (isSystemInDarkTheme()) FreeContainerDark else FreeContainerLight

@Composable
fun busyContainerColor(): Color = if (isSystemInDarkTheme()) BusyContainerDark else BusyContainerLight
