package org.christophertwo.car.core.navigation.coordinator

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Puente entre el widget de acción rápida y la pantalla del mapa.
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
