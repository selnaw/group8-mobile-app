package com.group8.campusspace.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.group8.campusspace.R
import com.group8.campusspace.domain.model.Equipment

@Composable
fun EquipmentChip(
    equipment: Equipment,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = stringResource(equipment.labelRes()),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun Equipment.labelRes(): Int = when (this) {
    Equipment.SOCKET -> R.string.equipment_socket
    Equipment.AIR_CONDITIONER -> R.string.equipment_air_conditioner
    Equipment.PROJECTOR -> R.string.equipment_projector
    Equipment.WINDOW -> R.string.equipment_window
    Equipment.WHITEBOARD -> R.string.equipment_whiteboard
}
