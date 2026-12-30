package org.christophertwo.car.feature.parking.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.Location_on
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.milliseconds
import org.christophertwo.car.core.common.MAPLIBRE_STYLE_URL
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.include
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

/**
 * Muestra un BottomSheet con el mapa mostrando la ubicación exacta del spot.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotLocationMapSheet(
    spot: ParkingSpot,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val spotPosition = remember(spot.latitude, spot.longitude) {
        Position(latitude = spot.latitude, longitude = spot.longitude)
    }

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri(MAPLIBRE_STYLE_URL),
        initialCameraPosition = CameraPosition(
            center = spotPosition,
            zoom = 16.0,
            bearing = 0.0,
            pitch = 0.0,
        ),
    )

    LaunchedEffect(spot.latitude, spot.longitude) {
        if (!mapState.isClosed) {
            mapState.animateCamera(
                update = CameraUpdate(center = spotPosition, zoom = 16.0),
                animation = CameraAnimation.Ease { duration = 300.milliseconds },
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "Ubicación del aparcamiento",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${spot.latitude.toCoordinateString()}, ${spot.longitude.toCoordinateString()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
            ) {
                MaplibreMap(
                    modifier = Modifier.matchParentSize(),
                    state = mapState,
                ) {
                    Box(
                        modifier = Modifier
                            .placedAt(spotPosition, alignment = Alignment.BottomCenter)
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MaterialIcons.Filled.Location_on,
                            contentDescription = "Aparcamiento",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    include(MapOverlay.Default)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun Double.toCoordinateString(): String {
    val scaled = (this * 1_000_000.0).roundToLong()
    val sign = if (scaled < 0) "-" else ""
    val absolute = abs(scaled)
    val whole = absolute / 1_000_000
    val fraction = (absolute % 1_000_000).toString().padStart(6, '0')
    return "$sign$whole.$fraction"
}
