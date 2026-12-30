package org.christophertwo.car.feature.parking.domain.service

/**
 * Controla el timer nativo del aparcamiento activo y sus notificaciones.
 * Solo puede existir un timer activo a la vez: iniciar uno nuevo reemplaza al anterior.
 */
interface ParkingNotificationService {
    fun startTimer(ticketId: Long, endTimeMillis: Long)
    fun cancelTimer(ticketId: Long)
    fun cancelAllTimers()
}
