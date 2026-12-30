package org.christophertwo.car.feature.parking.data.widget

internal data class ParkSpotWidgetState(
    val ticketId: Long,
    val latitude: Double,
    val longitude: Double,
    val note: String,
    val savedAtLabel: String,
    val parkUntilMillis: Long?,
    val userLatitude: Double?,
    val userLongitude: Double?,
) {
    fun mapSignature(): String = buildString {
        append(ticketId).append('|')
        append(latitude).append('|')
        append(longitude).append('|')
        append(userLatitude ?: "none").append('|')
        append(userLongitude ?: "none")
    }
}
