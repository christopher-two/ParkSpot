package org.christophertwo.car.feature.parking.domain.usecase

import kotlinx.datetime.LocalDateTime
import org.christophertwo.car.feature.parking.domain.repository.ParkingRepository

class ReuseParkingSpotUseCase(
    private val repository: ParkingRepository,
) {
    suspend operator fun invoke(id: Long, savedAt: LocalDateTime) {
        repository.reactivateParkingSpot(id, savedAt)
    }
}
