package org.christophertwo.car.feature.history.presentation

import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

enum class HistoryFilter(val label: String) {
    All("Todos"),
    Active("Activos"),
    Inactive("Pasados"),
}

data class HistoryState(
    val parkingSpots: List<ParkingSpot> = emptyList(),
    val filteredSpots: List<ParkingSpot> = emptyList(),
    val searchQuery: String = "",
    val filter: HistoryFilter = HistoryFilter.All,
    val isLoading: Boolean = false,
)
