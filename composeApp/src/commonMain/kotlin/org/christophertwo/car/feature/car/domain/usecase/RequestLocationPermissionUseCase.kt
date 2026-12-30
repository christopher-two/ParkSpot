package org.christophertwo.car.feature.car.domain.usecase

import org.christophertwo.car.feature.car.domain.repository.LocationPermissionRepository

class RequestLocationPermissionUseCase(
    private val repository: LocationPermissionRepository,
) {
    suspend operator fun invoke(): Boolean = repository.requestLocationPermission()
}
