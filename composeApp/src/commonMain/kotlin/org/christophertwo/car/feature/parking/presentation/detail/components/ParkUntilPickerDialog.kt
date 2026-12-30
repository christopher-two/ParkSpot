@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.parking.presentation.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun ParkUntilPickerDialog(
    initialHours: Int,
    initialMinutes: Int,
    onHoursChanged: (Int) -> Unit,
    onMinutesChanged: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "¿Hasta qué hora?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text(
                    text = "Selecciona la hora hasta la que estarás aparcado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TimeUnitSelector(
                        label = "Horas",
                        value = initialHours.toString().padStart(2, '0'),
                        onDecrease = { onHoursChanged((initialHours - 1).coerceIn(0, 23)) },
                        onIncrease = { onHoursChanged((initialHours + 1).coerceIn(0, 23)) },
                        modifier = Modifier.weight(1f),
                    )
                    TimeUnitSelector(
                        label = "Minutos",
                        value = initialMinutes.toString().padStart(2, '0'),
                        onDecrease = {
                            val options = listOf(0, 15, 30, 45)
                            val idx = options.indexOf(initialMinutes).coerceAtLeast(0)
                            onMinutesChanged(options[if (idx == 0) options.lastIndex else idx - 1])
                        },
                        onIncrease = {
                            val options = listOf(0, 15, 30, 45)
                            val idx = options.indexOf(initialMinutes).coerceAtLeast(0)
                            onMinutesChanged(options[if (idx == options.lastIndex) 0 else idx + 1])
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            ButtonGroup(
                overflowIndicator = { menuState ->
                    ButtonGroupDefaults.OverflowIndicator(menuState)
                },
            ) {
                clickableItem(
                    onClick = onDismiss,
                    label = "Cancelar",
                )
                clickableItem(
                    onClick = onConfirm,
                    label = "Guardar",
                )
            }
        },
    )
}
