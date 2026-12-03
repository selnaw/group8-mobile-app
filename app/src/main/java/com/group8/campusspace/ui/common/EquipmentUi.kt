package com.group8.campusspace.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Window
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.group8.campusspace.R
import com.group8.campusspace.domain.model.Equipment

/** 设备 → 文案资源 id。首页、详情页共用，避免两处各写一份 when。 */
fun Equipment.labelRes(): Int = when (this) {
    Equipment.SOCKET -> R.string.equipment_socket
    Equipment.AIR_CONDITIONER -> R.string.equipment_air_conditioner
    Equipment.PROJECTOR -> R.string.equipment_projector
    Equipment.WINDOW -> R.string.equipment_window
    Equipment.WHITEBOARD -> R.string.equipment_whiteboard
}

/** 设备 → 图标，用 Material 里现成的语义图标，不额外画素材。 */
fun Equipment.icon(): ImageVector = when (this) {
    Equipment.SOCKET -> Icons.Outlined.Power
    Equipment.AIR_CONDITIONER -> Icons.Outlined.AcUnit
    Equipment.PROJECTOR -> Icons.Outlined.Videocam
    Equipment.WINDOW -> Icons.Outlined.Window
    Equipment.WHITEBOARD -> Icons.Outlined.Edit
}

@Composable
fun Equipment.label(): String = stringResource(labelRes())
