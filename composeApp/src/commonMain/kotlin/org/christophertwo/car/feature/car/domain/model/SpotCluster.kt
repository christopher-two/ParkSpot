package org.christophertwo.car.feature.car.domain.model

import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

data class SpotCluster(
    val spots: List<ParkingSpot>,
    val latitude: Double,
    val longitude: Double,
)
