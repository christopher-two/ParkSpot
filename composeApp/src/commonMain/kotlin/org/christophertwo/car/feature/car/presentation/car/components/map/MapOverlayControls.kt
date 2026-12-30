package org.christophertwo.car.feature.car.presentation.car.components.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Add
import com.composables.icons.materialicons.filled.Location_on
import com.composables.icons.materialicons.filled.Remove
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun MapOverlayControls(
    modifier: Modifier = Modifier,
    onZoomInClick: () -> Unit,
    onZoomOutClick: () -> Unit,
    onCenterClick: () -> Unit,
    onParkHereClick: () -> Unit,
    isSelectingSpotLocation: Boolean = false,
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
        horizontalAlignment = Alignment.End,
    ) {
        // Botones de zoom + centrar a la derecha
        IconButton(
            onClick = onCenterClick,
            modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface),
        ) {
            Icon(MaterialIcons.Filled.Location_on, contentDescription = "Centrar ubicación")
        }
        IconButton(
            onClick = onZoomInClick,
            modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface),
        ) {
            Icon(MaterialIcons.Filled.Add, contentDescription = "Acercar")
        }
        IconButton(
            onClick = onZoomOutClick,
            modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface),
        ) {
            Icon(MaterialIcons.Filled.Remove, contentDescription = "Alejar", modifier = Modifier.size(24.dp))
        }

        // FAB principal — Aparcar aquí
        ExtendedFloatingActionButton(
            onClick = onParkHereClick,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = {
                Icon(
                    imageVector = MaterialIcons.Filled.Location_on,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            text = {
                Text(
                    if (isSelectingSpotLocation) "Confirmar punto"
                    else "Aparcar aquí"
                )
            },
        )
    }
}
