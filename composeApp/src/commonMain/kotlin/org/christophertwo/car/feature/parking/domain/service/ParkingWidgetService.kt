package org.christophertwo.car.feature.parking.domain.service

import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

/**
 * Sincroniza el estado del aparcamiento activo con los widgets de la plataforma.
 */
interface ParkingWidgetService {
    fun syncActiveSpot(spot: ParkingSpot?)
    fun updateUserLocation(latitude: Double, longitude: Double)
}
