package com.group8.campusspace.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.group8.campusspace.domain.model.BusyLevel
import com.group8.campusspace.domain.model.MachineStatus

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

/** 拥挤程度的文字色：空闲绿、适中黄、拥挤红。 */
@Composable
fun busyColor(level: BusyLevel): Color {
    val dark = isSystemInDarkTheme()
    return when (level) {
        BusyLevel.IDLE -> if (dark) StatusFreeDark else StatusFree
        BusyLevel.NORMAL -> if (dark) StatusNormalDark else StatusNormal
        BusyLevel.BUSY -> if (dark) StatusBusyDark else StatusBusy
    }
}

@Composable
fun busyContainerColor(level: BusyLevel): Color {
    val dark = isSystemInDarkTheme()
    return when (level) {
        BusyLevel.IDLE -> if (dark) FreeContainerDark else FreeContainerLight
        BusyLevel.NORMAL -> if (dark) NormalContainerDark else NormalContainerLight
        BusyLevel.BUSY -> if (dark) BusyContainerDarkNew else BusyContainerLightNew
    }
}

/** 洗衣设备状态色：空闲绿、运行中蓝。 */
@Composable
fun machineColor(status: MachineStatus): Color {
    val dark = isSystemInDarkTheme()
    return when (status) {
        MachineStatus.IDLE -> if (dark) StatusFreeDark else StatusFree
        MachineStatus.RUNNING -> if (dark) PrimaryBlueDark else PrimaryBlue
    }
}

@Composable
fun machineContainerColor(status: MachineStatus): Color {
    val dark = isSystemInDarkTheme()
    return when (status) {
        MachineStatus.IDLE -> if (dark) FreeContainerDark else FreeContainerLight
        MachineStatus.RUNNING -> if (dark) PrimaryContainerDark else PrimaryContainerLight
    }
}

@Composable
fun freeContainerColor(): Color = if (isSystemInDarkTheme()) FreeContainerDark else FreeContainerLight

@Composable
fun normalContainerColor(): Color = if (isSystemInDarkTheme()) NormalContainerDark else NormalContainerLight
