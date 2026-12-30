@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.parking.presentation.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Close
import com.composables.icons.materialicons.filled.Schedule
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.christophertwo.car.core.common.format.formatTime
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

@Composable
internal fun TimerCard(
    spot: ParkingSpot,
    remainingSeconds: Long?,
    onSetTimer: () -> Unit,
    onClearTimer: () -> Unit,
) {
    val isExpired = remainingSeconds != null && remainingSeconds <= 0L
    val isWarning = remainingSeconds != null && remainingSeconds in 1L..300L
    val accentContainer = when {
        isExpired || isWarning -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val accentContent = when {
        isExpired || isWarning -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = MaterialShapes.Cookie4Sided.toShape(),
                    color = accentContainer,
                    contentColor = accentContent,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tiempo de aparcamiento",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    spot.parkUntil?.let { until ->
                        Text(
                            text = "Hasta las ${formatTime(until)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (remainingSeconds != null) {
                val hours = remainingSeconds / 3600
                val minutes = (remainingSeconds % 3600) / 60
                val seconds = remainingSeconds % 60
                Text(
                    text = if (isExpired) {
                        "¡Tiempo expirado!"
                    } else {
                        "${hours.toString().padStart(2, '0')}:${
                            minutes.toString().padStart(2, '0')
                        }:${seconds.toString().padStart(2, '0')}"
                    },
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isExpired || isWarning -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                )
            }

            ButtonGroup(
                overflowIndicator = { menuState ->
                    ButtonGroupDefaults.OverflowIndicator(menuState)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                clickableItem(
                    onClick = onSetTimer,
                    label = "Cambiar hora",
                    icon = {
                        Icon(
                            imageVector = MaterialIcons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    weight = 1f,
                )
                clickableItem(
                    onClick = onClearTimer,
                    label = "Quitar",
                    icon = {
                        Icon(
                            imageVector = MaterialIcons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    weight = 1f,
                )
            }
        }
    }
}
