package org.christophertwo.car.feature.car.presentation.car.intent

import org.christophertwo.car.feature.car.domain.model.ParkingMarker
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

sealed interface CarIntent {
    data class OnMapClicked(val latitude: Double, val longitude: Double) : CarIntent
    data class OnMapCenterChanged(val latitude: Double, val longitude: Double) : CarIntent
    data class OnSpotClicked(val spot: ParkingSpot) : CarIntent
    data object OnParkHere : CarIntent
    data object OnConfirmSpotSelection : CarIntent
    data object OnAddSpotDismissed : CarIntent
    data object OnZoomIn : CarIntent
    data object OnZoomOut : CarIntent
    data object OnCenterLocation : CarIntent
    data class OnMarkerSelected(val marker: ParkingMarker) : CarIntent
    data object OnMarkerDismissed : CarIntent
    data object OnSave : CarIntent
    data class OnNoteChanged(val text: String) : CarIntent
    data class OnPhotoAdded(val path: String) : CarIntent
    data class OnPhotoRemoved(val index: Int) : CarIntent
    data class OnSetParkUntilMinutes(val minutes: Int) : CarIntent
    data object OnClearParkUntil : CarIntent
}
