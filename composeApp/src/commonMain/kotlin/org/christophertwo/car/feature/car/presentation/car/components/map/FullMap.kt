@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.christophertwo.car.feature.car.presentation.car.components.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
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
import org.christophertwo.car.core.common.map.MapConfig
import org.christophertwo.car.feature.car.domain.usecase.ClusterParkingSpotsUseCase
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
public fun FullMap(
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
        baseStyle = BaseStyle.Uri(MapConfig.STYLE_URL),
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
    val clusterParkingSpotsUseCase = remember { ClusterParkingSpotsUseCase() }
    val recentClusters = remember(recentSpots, clusterZoom, userLocation.latitude) {
        clusterParkingSpotsUseCase(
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
