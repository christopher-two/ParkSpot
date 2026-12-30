package org.christophertwo.car.feature.parking.domain.usecase

import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.christophertwo.car.feature.parking.domain.service.ParkingWidgetService

class SyncActiveWidgetUseCase(
    private val widgetService: ParkingWidgetService,
) {
    operator fun invoke(spot: ParkingSpot?) {
        widgetService.syncActiveSpot(spot)
    }
}
