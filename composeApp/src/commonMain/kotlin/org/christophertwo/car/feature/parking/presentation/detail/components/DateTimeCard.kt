@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.parking.presentation.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Calendar_today
import com.composables.icons.materialicons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.datetime.number
import org.christophertwo.car.core.common.format.formatTime
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

@Composable
internal fun DateTimeCard(spot: ParkingSpot) {
    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DateInfoItem(
                icon = MaterialIcons.Filled.Calendar_today,
                label = "Fecha",
                value = "${spot.savedAt.day.toString().padStart(2, '0')}/" +
                    "${spot.savedAt.month.number.toString().padStart(2, '0')}/" +
                    "${spot.savedAt.year}",
                modifier = Modifier.weight(1f),
            )
            DateInfoItem(
                icon = MaterialIcons.Filled.Schedule,
                label = "Hora",
                value = formatTime(spot.savedAt),
                modifier = Modifier.weight(1f),
            )
        }
    }
}
