package org.christophertwo.car.feature.map.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.christophertwo.car.core.common.MAPLIBRE_STYLE_URL
import org.christophertwo.car.feature.car.domain.model.UserLocation
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.overlay.BasicExpandingAttributionButton
import org.maplibre.compose.overlay.MaplibreLogo
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@Composable
fun FullMap(
    modifier: Modifier = Modifier,
    userLocation: UserLocation,
    parkingSpots: List<ParkingSpot> = emptyList(),
    onMapClick: (latitude: Double, longitude: Double) -> Unit = { _, _ -> },
    onCameraCenterChanged: (latitude: Double, longitude: Double) -> Unit = { _, _ -> },
    onSpotClick: (ParkingSpot) -> Unit = {},
    cameraCenterTrigger: Int = 0,
    zoomLevel: Double = 16.0,
    locationReady: Boolean = false,
    selectedSpotLatitude: Double? = null,
    selectedSpotLongitude: Double? = null,
    isSelectingSpotLocation: Boolean = false,
    focusSpotLatitude: Double? = null,
    focusSpotLongitude: Double? = null,
    focusSpotTrigger: Int = 0,
) {
    if (!locationReady) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val userPosition = remember(userLocation.latitude, userLocation.longitude) {
        Position(latitude = userLocation.latitude, longitude = userLocation.longitude)
    }

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri(MAPLIBRE_STYLE_URL),
        initialCameraPosition = CameraPosition(
            center = userPosition,
            zoom = zoomLevel,
            bearing = 0.0,
            pitch = 0.0,
        ),
    )
    val scope = rememberCoroutineScope()

    // Zoom in/out: animación suave de 300ms
    LaunchedEffect(zoomLevel) {
        if (!mapState.isClosed) {
            mapState.animateCamera(
                update = CameraUpdate(zoom = zoomLevel),
                animation = CameraAnimation.Ease { duration = 300.milliseconds },
            )
        }
    }

    // Botón de centrar: flyTo animado al usuario
    LaunchedEffect(cameraCenterTrigger) {
        if (cameraCenterTrigger > 0 && !mapState.isClosed) {
            mapState.animateCamera(
                update = CameraUpdate(
                    center = Position(
                        latitude = userLocation.latitude,
                        longitude = userLocation.longitude,
                    ),
                    zoom = zoomLevel,
                    bearing = 0.0,
                    pitch = 0.0,
                ),
                animation = CameraAnimation.Fly { duration = 1200.milliseconds },
            )
        }
    }

    // Foco externo: anima hacia un spot concreto (ej. desde ParkingDetail)
    LaunchedEffect(focusSpotTrigger, focusSpotLatitude, focusSpotLongitude) {
        if (
            focusSpotTrigger > 0 &&
            focusSpotLatitude != null &&
            focusSpotLongitude != null &&
            !mapState.isClosed
        ) {
            mapState.animateCamera(
                update = CameraUpdate(
                    center = Position(
                        latitude = focusSpotLatitude,
                        longitude = focusSpotLongitude,
                    ),
                    zoom = 18.0,
                    bearing = 0.0,
                    pitch = 0.0,
                ),
                animation = CameraAnimation.Fly { duration = 1400.milliseconds },
            )
        }
    }

    // Mientras selecciona spot, la coordenada sigue el centro del mapa.
    LaunchedEffect(isSelectingSpotLocation, mapState) {
        while (isSelectingSpotLocation) {
            val center = mapState.cameraPosition.center
            onCameraCenterChanged(center.latitude, center.longitude)
            delay(120L)
        }
    }

    val interactions = MapInteractions {
        onClick { event ->
            val position = event.position
            if (position != null) {
                if (isSelectingSpotLocation) {
                    scope.launch {
                        mapState.animateCamera(
                            update = CameraUpdate(center = position),
                            animation = CameraAnimation.Ease { duration = 300.milliseconds },
                        )
                    }
                }
                onMapClick(position.latitude, position.longitude)
            }
            ClickResult.Consume
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState,
            interactions = interactions,
        ) {
            UserLocationMarker(
                modifier = Modifier.placedAt(
                    position = userPosition,
                    alignment = Alignment.Center,
                ),
            )

            parkingSpots.forEach { spot ->
                SpotMapMarker(
                    spot = spot,
                    onClick = { onSpotClick(spot) },
                    modifier = Modifier.placedAt(
                        position = Position(latitude = spot.latitude, longitude = spot.longitude),
                        alignment = Alignment.BottomCenter,
                    ),
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MaplibreLogo()
                BasicExpandingAttributionButton(contentAlignment = Alignment.BottomStart)
            }
        }

        if (isSelectingSpotLocation) {
            DraftSpotCenterMarker(
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun UserLocationMarker(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(22.dp)
            .shadow(4.dp, CircleShape)
            .background(Color(0xFF1E88E5), CircleShape)
            .border(3.dp, Color.White, CircleShape),
    )
}

@Composable
private fun DraftSpotCenterMarker(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(54.dp)
            .shadow(8.dp, CircleShape)
            .background(MaterialTheme.colorScheme.tertiary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = "Punto seleccionado",
            tint = MaterialTheme.colorScheme.onTertiary,
            modifier = Modifier.size(36.dp),
        )
    }
}

/**
 * Marcador del spot en el mapa.
 * Si el spot tiene parkUntil, muestra un countdown en tiempo real.
 */
@Composable
private fun SpotMapMarker(
    spot: ParkingSpot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var remainingSeconds by remember(spot.parkUntil) {
        val initial: Long = spot.parkUntil?.let { until ->
            val now = kotlin.time.Clock.System.now()
            val untilInstant = until.toInstant(TimeZone.currentSystemDefault())
            val diff = untilInstant.epochSeconds - now.epochSeconds
            diff.coerceAtLeast(0L)
        } ?: -1L
        mutableLongStateOf(initial)
    }

    LaunchedEffect(spot.parkUntil) {
        if (spot.parkUntil != null) {
            while (remainingSeconds > 0L) {
                delay(1_000L)
                val now = kotlin.time.Clock.System.now()
                val untilInstant = spot.parkUntil.toInstant(TimeZone.currentSystemDefault())
                remainingSeconds = (untilInstant.epochSeconds - now.epochSeconds).coerceAtLeast(0L)
            }
        }
    }

    val hasTimer = spot.parkUntil != null
    val isExpired = hasTimer && remainingSeconds <= 0L
    val isWarning = hasTimer && remainingSeconds in 1L..300L

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable { onClick() },
    ) {
        // Badge del timer (encima del pin)
        if (hasTimer) {
            val h = remainingSeconds / 3600L
            val m = (remainingSeconds % 3600L) / 60L
            val s = remainingSeconds % 60L
            val timerText = when {
                isExpired -> "EXP"
                h > 0L -> "${h}h${m.toString().padStart(2, '0')}m"
                else -> "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
            }
            Text(
                text = timerText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .shadow(2.dp, RoundedCornerShape(8.dp))
                    .background(
                        color = when {
                            isExpired -> MaterialTheme.colorScheme.error
                            isWarning -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.primary
                        },
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .widthIn(min = 40.dp),
            )
        }

        // Pin circular
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = when {
                        isExpired -> MaterialTheme.colorScheme.error
                        isWarning -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.primary
                    },
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Aparcamiento",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}
