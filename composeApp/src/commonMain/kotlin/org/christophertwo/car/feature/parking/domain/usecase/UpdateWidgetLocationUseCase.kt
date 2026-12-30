package org.christophertwo.car.feature.parking.domain.usecase

import org.christophertwo.car.feature.parking.domain.service.ParkingWidgetService

class UpdateWidgetLocationUseCase(
    private val widgetService: ParkingWidgetService,
) {
    operator fun invoke(latitude: Double, longitude: Double) {
        widgetService.updateUserLocation(latitude, longitude)
    }
}
