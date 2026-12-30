package org.christophertwo.car.core.camera

/**
 * Handle para disparar la captura de foto.
 * La implementación real está en cada plataforma.
 */
interface CameraCaptureLauncher {
    fun launch()
}
