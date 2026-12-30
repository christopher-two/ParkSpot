package org.christophertwo.car.feature.parking.data.widget

import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.christophertwo.car.feature.parking.domain.service.ParkingWidgetService

object NoOpParkingWidgetService : ParkingWidgetService {
    override fun syncActiveSpot(spot: ParkingSpot?) = Unit
    override fun updateUserLocation(latitude: Double, longitude: Double) = Unit
}
