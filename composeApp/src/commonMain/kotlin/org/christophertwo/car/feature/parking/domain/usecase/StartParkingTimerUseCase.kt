package org.christophertwo.car.feature.parking.domain.usecase

import org.christophertwo.car.feature.parking.domain.service.ParkingNotificationService

class StartParkingTimerUseCase(
    private val notificationService: ParkingNotificationService,
) {
    operator fun invoke(ticketId: Long, endTimeMillis: Long) {
        notificationService.startTimer(ticketId, endTimeMillis)
    }
}
