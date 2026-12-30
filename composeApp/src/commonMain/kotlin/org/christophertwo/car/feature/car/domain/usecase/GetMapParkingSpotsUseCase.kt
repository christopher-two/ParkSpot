package org.christophertwo.car.feature.car.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.christophertwo.car.feature.parking.domain.usecase.GetAllParkingSpotsUseCase

class GetMapParkingSpotsUseCase(
    private val getAllParkingSpotsUseCase: GetAllParkingSpotsUseCase,
) {
    operator fun invoke(): Flow<List<ParkingSpot>> =
        getAllParkingSpotsUseCase().map { spots ->
            val activeSpots = spots.filter { spot -> spot.isActive }
            val recentSpots = spots.filter { spot -> !spot.isActive }.take(RECENT_MAP_SPOTS_LIMIT)
            activeSpots + recentSpots
        }

    private companion object {
        const val RECENT_MAP_SPOTS_LIMIT = 10
    }
}
