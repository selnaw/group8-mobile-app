package com.group8.campusspace.ui.heatmap.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.group8.campusspace.R
import com.group8.campusspace.domain.model.OccupancyLevel
import com.group8.campusspace.domain.model.RoomAvailability
import com.group8.campusspace.ui.common.formatHm
import com.group8.campusspace.ui.theme.busyContainerColor
import com.group8.campusspace.ui.theme.freeContainerColor
import com.group8.campusspace.ui.theme.occupancyColor

@Composable
fun RoomGridCell(
    availability: RoomAvailability,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFree = availability.isFreeNow
    val statusColor = occupancyColor(
        if (isFree) OccupancyLevel.FREE else OccupancyLevel.BUSY
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.15f),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFree) freeContainerColor() else busyContainerColor()
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = availability.room.roomNo,
                style = MaterialTheme.typography.titleMedium
            )
            Column {
                Text(
                    text = stringResource(
                        if (isFree) R.string.status_free_now else R.string.status_in_class
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
                Spacer(Modifier.height(2.dp))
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
