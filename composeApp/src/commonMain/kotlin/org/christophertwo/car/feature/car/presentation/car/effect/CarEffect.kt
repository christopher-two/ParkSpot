package org.christophertwo.car.feature.car.presentation.car.effect

sealed interface CarEffect {
    data class ShowMessage(val message: String) : CarEffect
    data class NavigateToParkingDetail(val spotId: Long) : CarEffect
}
