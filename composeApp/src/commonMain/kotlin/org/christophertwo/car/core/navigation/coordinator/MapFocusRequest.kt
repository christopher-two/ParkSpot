package org.christophertwo.car.core.navigation.coordinator

data class MapFocusRequest(
    val latitude: Double,
    val longitude: Double,
    val requestId: Long,
)
