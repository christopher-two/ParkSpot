package org.christophertwo.car.feature.history.presentation.history.intent

import org.christophertwo.car.feature.history.presentation.history.state.HistoryFilter

sealed interface HistoryIntent {
    data class OnSearchQueryChanged(val query: String) : HistoryIntent
    data class OnFilterChanged(val filter: HistoryFilter) : HistoryIntent
    data class OnParkingSpotClicked(val id: Long) : HistoryIntent
    data class OnDeleteParkingSpot(val id: Long) : HistoryIntent
}
