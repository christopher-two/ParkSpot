@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.parking.presentation.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun TimeUnitSelector(
    label: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        ButtonGroup(
            overflowIndicator = { menuState ->
                ButtonGroupDefaults.OverflowIndicator(menuState)
            },
        ) {
            customItem(
                buttonGroupContent = {
                    FilledTonalIconButton(
                        onClick = onDecrease,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Text(
                            text = "−",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                menuContent = { menuState ->
                    DropdownMenuItem(
                        text = { Text("Disminuir") },
                        onClick = {
                            onDecrease()
                            menuState.dismiss()
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                },
            )
            customItem(
                buttonGroupContent = {
                    FilledTonalIconButton(
                        onClick = onIncrease,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                menuContent = { menuState ->
                    DropdownMenuItem(
                        text = { Text("Aumentar") },
                        onClick = {
                            onIncrease()
                            menuState.dismiss()
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                },
            )
        }
    }
}
