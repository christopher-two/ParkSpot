package org.christophertwo.car.feature.history.presentation.history.effect

sealed interface HistoryEffect {
    data class NavigateToParkingDetail(val spotId: Long) : HistoryEffect
}
