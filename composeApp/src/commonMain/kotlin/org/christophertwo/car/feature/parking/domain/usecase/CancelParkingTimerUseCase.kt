package org.christophertwo.car.feature.parking.domain.usecase

import org.christophertwo.car.feature.parking.domain.service.ParkingNotificationService

class CancelParkingTimerUseCase(
    private val notificationService: ParkingNotificationService,
) {
    operator fun invoke(ticketId: Long) {
        notificationService.cancelTimer(ticketId)
    }
}
