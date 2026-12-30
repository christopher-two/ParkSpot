package org.christophertwo.car.feature.parking.domain.usecase

import org.christophertwo.car.feature.parking.domain.service.ParkingNotificationService

class CancelAllParkingTimersUseCase(
    private val notificationService: ParkingNotificationService,
) {
    operator fun invoke() {
        notificationService.cancelAllTimers()
    }
}
