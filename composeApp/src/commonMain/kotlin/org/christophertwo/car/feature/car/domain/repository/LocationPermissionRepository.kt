package org.christophertwo.car.feature.car.domain.repository

interface LocationPermissionRepository {
    suspend fun requestLocationPermission(): Boolean
}
