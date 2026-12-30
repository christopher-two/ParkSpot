package org.christophertwo.car.feature.parking.presentation.detail.intent

import kotlinx.datetime.LocalDateTime

sealed interface ParkingDetailIntent {
    data class LoadSpot(val id: Long) : ParkingDetailIntent
    data object OnBack : ParkingDetailIntent
    data object OnMarkInactive : ParkingDetailIntent
    data object OnReuseSpot : ParkingDetailIntent
    data object OnShowLocationMap : ParkingDetailIntent
    data object OnShowParkUntilPicker : ParkingDetailIntent
    data object OnDismissParkUntilPicker : ParkingDetailIntent
    data class OnSaveParkUntil(val parkUntil: LocalDateTime) : ParkingDetailIntent
    data object OnClearParkUntil : ParkingDetailIntent
    data class OnPickerHoursChanged(val hours: Int) : ParkingDetailIntent
    data class OnPickerMinutesChanged(val minutes: Int) : ParkingDetailIntent
}
