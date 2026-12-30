package org.christophertwo.car.feature.widget

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

/**
 * Sincroniza el estado del aparcamiento activo con los widgets de la plataforma.
 */
interface ParkingWidgetService {
    fun syncActiveSpot(spot: ParkingSpot?)
    fun updateUserLocation(latitude: Double, longitude: Double)
}

object NoOpParkingWidgetService : ParkingWidgetService {
    override fun syncActiveSpot(spot: ParkingSpot?) = Unit
    override fun updateUserLocation(latitude: Double, longitude: Double) = Unit
}

object ParkingWidgetDeepLink {
    const val ACTION_START_PARKING = "org.christophertwo.car.widget.START_PARKING"
    const val ACTION_OPEN_MAP = "org.christophertwo.car.widget.OPEN_MAP"
    const val ACTION_OPEN_DETAIL = "org.christophertwo.car.widget.OPEN_DETAIL"

    const val EXTRA_LATITUDE = "org.christophertwo.car.widget.EXTRA_LATITUDE"
    const val EXTRA_LONGITUDE = "org.christophertwo.car.widget.EXTRA_LONGITUDE"
}

/**
 * Puente entre el widget de acción rápida y CarViewModel.
 * El widget solo deja una solicitud pendiente; cuando el mapa está listo se inicia la selección.
 */
object ParkingWidgetCoordinator {
    private val _startParkingPending = MutableStateFlow(false)
    val startParkingPending = _startParkingPending.asStateFlow()

    fun requestStartParking() {
        _startParkingPending.value = true
    }

    fun consumeStartParking() {
        _startParkingPending.value = false
    }
}
