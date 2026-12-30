package org.christophertwo.car.feature.car.data.repository

import dev.icerock.moko.permissions.DeniedAlwaysException
import dev.icerock.moko.permissions.DeniedException
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.PermissionsController
import dev.icerock.moko.permissions.location.COARSE_LOCATION
import dev.icerock.moko.permissions.location.LOCATION
import org.christophertwo.car.feature.car.domain.repository.LocationPermissionRepository

class LocationPermissionRepositoryImpl(
    private val permissionsController: PermissionsController,
) : LocationPermissionRepository {

    override suspend fun requestLocationPermission(): Boolean {
        return try {
            permissionsController.providePermission(Permission.LOCATION)
            permissionsController.providePermission(Permission.COARSE_LOCATION)
            true
        } catch (_: DeniedAlwaysException) {
            false
        } catch (_: DeniedException) {
            false
        }
    }
}
