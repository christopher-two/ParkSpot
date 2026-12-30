package org.christophertwo.car.feature.parking.presentation.detail.effect

sealed interface ParkingDetailEffect {
    data object NavigateBack : ParkingDetailEffect
    data class OpenOnMap(val latitude: Double, val longitude: Double) : ParkingDetailEffect
}
