package org.christophertwo.car.feature.parking.presentation.detail.state

import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

data class ParkingDetailState(
    val spot: ParkingSpot? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val showParkUntilPicker: Boolean = false,
    val pickerHours: Int = 0,
    val pickerMinutes: Int = 0,
    val remainingSeconds: Long? = null,
)
