@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package org.christophertwo.car.feature.map.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.filled.History
import com.composables.icons.materialicons.filled.Location_on
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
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

private const val CLUSTER_RADIUS_DP = 64.0

private data class SpotCluster(
    val spots: List<ParkingSpot>,
    val latitude: Double,
    val longitude: Double,
)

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
            LoadingIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary,
            )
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

    var clusterZoom by remember { mutableStateOf(zoomLevel) }
    LaunchedEffect(mapState) {
        snapshotFlow { mapState.cameraPosition.zoom }
            .map { (it * 4.0).roundToInt() / 4.0 }
            .distinctUntilChanged()
            .collect { clusterZoom = it }
    }

    val activeSpots = remember(parkingSpots) { parkingSpots.filter { it.isActive } }
    val recentSpots = remember(parkingSpots) { parkingSpots.filter { !it.isActive } }
    val recentClusters = remember(recentSpots, clusterZoom, userLocation.latitude) {
        clusterInactiveSpots(
            spots = recentSpots,
            zoom = clusterZoom,
            referenceLatitude = userLocation.latitude,
        )
    }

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

            // Primero los aparcamientos recientes (o sus clusters).
            recentClusters.forEach { cluster ->
                if (cluster.spots.size == 1) {
                    val spot = cluster.spots.first()
                    PreviousSpotMarker(
                        spot = spot,
                        onClick = { onSpotClick(spot) },
                        modifier = Modifier.placedAt(
                            position = Position(latitude = spot.latitude, longitude = spot.longitude),
                            alignment = Alignment.Center,
                        ),
                    )
                } else {
                    SpotClusterMarker(
                        cluster = cluster,
                        onClick = {
                            scope.launch {
                                if (!mapState.isClosed) {
                                    mapState.animateCamera(
                                        update = CameraUpdate(
                                            center = Position(
                                                latitude = cluster.latitude,
                                                longitude = cluster.longitude,
                                            ),
                                            zoom = (mapState.cameraPosition.zoom + 2.0).coerceAtMost(18.0),
                                        ),
                                        animation = CameraAnimation.Ease {
                                            duration = 350.milliseconds
                                        },
                                    )
                                }
                            }
                        },
                        modifier = Modifier.placedAt(
                            position = Position(
                                latitude = cluster.latitude,
                                longitude = cluster.longitude,
                            ),
                            alignment = Alignment.Center,
                        ),
                    )
                }
            }

            // Los activos siempre se muestran individuales y encima del resto.
            activeSpots.forEach { spot ->
                ActiveSpotMarker(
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
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-24).dp),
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
            .size(20.dp)
            .background(Color(0xFF1E88E5), CircleShape)
            .border(3.dp, Color.White, CircleShape),
    )
}

@Composable
private fun DraftSpotCenterMarker(
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = MaterialIcons.Filled.Location_on,
        contentDescription = "Punto seleccionado",
        tint = MaterialTheme.colorScheme.tertiary,
        modifier = modifier.size(52.dp),
    )
}

@Composable
private fun PreviousSpotMarker(
    spot: ParkingSpot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = MaterialIcons.Filled.History,
        contentDescription = "Aparcamiento anterior",
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        modifier = modifier
            .size(28.dp)
            .clickable { onClick() },
    )
}

@Composable
private fun SpotClusterMarker(
    cluster: SpotCluster,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialShapes.Cookie9Sided.toShape(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shadowElevation = 2.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = MaterialIcons.Filled.History,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = cluster.spots.size.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

/**
 * Marcador del aparcamiento activo.
 * El pin y el contador se dibujan sin fondos para señalar el punto con mayor precisión.
 */
@Composable
private fun ActiveSpotMarker(
    spot: ParkingSpot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasTimer = spot.isActive && spot.parkUntil != null
    var remainingSeconds by remember(spot.parkUntil, spot.isActive) {
        val initial: Long = if (hasTimer) {
            val now = kotlin.time.Clock.System.now()
            val untilInstant = spot.parkUntil.toInstant(TimeZone.currentSystemDefault())
            (untilInstant.epochSeconds - now.epochSeconds).coerceAtLeast(0L)
        } else {
            -1L
        }
        mutableLongStateOf(initial)
    }

    LaunchedEffect(spot.parkUntil, spot.isActive) {
        if (hasTimer) {
            while (remainingSeconds > 0L) {
                delay(1_000L)
                val now = kotlin.time.Clock.System.now()
                val untilInstant = spot.parkUntil.toInstant(TimeZone.currentSystemDefault())
                remainingSeconds = (untilInstant.epochSeconds - now.epochSeconds).coerceAtLeast(0L)
            }
        }
    }

    val isExpired = hasTimer && remainingSeconds <= 0L
    val isWarning = hasTimer && remainingSeconds in 1L..300L
    val stateColor = when {
        isExpired || isWarning -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable { onClick() },
    ) {
        if (hasTimer) {
            val hours = remainingSeconds / 3600L
            val minutes = (remainingSeconds % 3600L) / 60L
            val seconds = remainingSeconds % 60L
            val timerText = when {
                isExpired -> "EXP"
                hours > 0L -> "${hours}h${minutes.toString().padStart(2, '0')}m"
                else -> "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
            }
            Text(
                text = timerText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = stateColor,
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }

        Icon(
            imageVector = MaterialIcons.Filled.Location_on,
            contentDescription = "Aparcamiento activo",
            tint = stateColor,
            modifier = Modifier.size(42.dp),
        )
    }
}

private class ClusterAccumulator(first: ParkingSpot) {
    val spots = mutableListOf(first)
    private var sumLatitude = first.latitude
    private var sumLongitude = first.longitude
    var latitude: Double = first.latitude
        private set
    var longitude: Double = first.longitude
        private set

    fun add(spot: ParkingSpot) {
        spots.add(spot)
        sumLatitude += spot.latitude
        sumLongitude += spot.longitude
        latitude = sumLatitude / spots.size
        longitude = sumLongitude / spots.size
    }
}

private fun clusterInactiveSpots(
    spots: List<ParkingSpot>,
    zoom: Double,
    referenceLatitude: Double,
): List<SpotCluster> {
    if (spots.isEmpty()) return emptyList()

    val latitudeRadians = referenceLatitude * PI / 180.0
    val metersPerDp = 78_271.5 * max(cos(latitudeRadians), 0.1) / 2.0.pow(zoom)
    val clusterRadiusMeters = CLUSTER_RADIUS_DP * metersPerDp

    val accumulators = mutableListOf<ClusterAccumulator>()
    for (spot in spots) {
        val existing = accumulators.firstOrNull { cluster ->
            haversineMeters(
                spot.latitude,
                spot.longitude,
                cluster.latitude,
                cluster.longitude,
            ) <= clusterRadiusMeters
        }
        if (existing != null) {
            existing.add(spot)
        } else {
            accumulators.add(ClusterAccumulator(spot))
        }
    }

    return accumulators.map { accumulator ->
        SpotCluster(
            spots = accumulator.spots,
            latitude = accumulator.latitude,
            longitude = accumulator.longitude,
        )
    }
}

private fun haversineMeters(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double,
): Double {
    val earthRadius = 6_371_000.0
    val dLat = (lat2 - lat1) * PI / 180.0
    val dLon = (lon2 - lon1) * PI / 180.0
    val a = sin(dLat / 2.0).pow(2) +
        cos(lat1 * PI / 180.0) * cos(lat2 * PI / 180.0) * sin(dLon / 2.0).pow(2)
    return 2.0 * earthRadius * asin(min(1.0, sqrt(a)))
}
