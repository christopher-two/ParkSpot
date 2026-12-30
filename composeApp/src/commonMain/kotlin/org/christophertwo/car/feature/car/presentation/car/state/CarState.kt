package org.christophertwo.car.feature.car.presentation.car.state

import kotlinx.datetime.LocalDateTime
import org.christophertwo.car.feature.car.domain.model.ParkingMarker
import org.christophertwo.car.feature.car.domain.model.UserLocation
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

data class CarState(
    val userLocation: UserLocation = UserLocation(latitude = 0.0, longitude = 0.0),
    val locationReady: Boolean = false,
    val markers: List<ParkingMarker> = emptyList(),
    val selectedMarker: ParkingMarker? = null,
    val parkingSpots: List<ParkingSpot> = emptyList(),
    val zoomLevel: Double = 16.0,
    val cameraCenterTrigger: Int = 0,
    val focusSpotLatitude: Double? = null,
    val focusSpotLongitude: Double? = null,
    val focusSpotTrigger: Int = 0,
    val showAddSpotDialog: Boolean = false,
    val isSelectingSpotLocation: Boolean = false,
    val selectedSpotLatitude: Double? = null,
    val selectedSpotLongitude: Double? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val photoPaths: List<String> = emptyList(),
    val note: String = "",
    val parkUntil: LocalDateTime? = null,
    val selectedTimerMinutes: Int? = null,
    val isSaving: Boolean = false,
    val permissionsGranted: Boolean = false,
)
