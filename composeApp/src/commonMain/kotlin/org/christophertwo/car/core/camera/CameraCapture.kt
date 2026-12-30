package org.christophertwo.car.core.camera

import androidx.compose.runtime.Composable

/**
 * Lanzador de cámara multiplataforma.
 * Llama a [onPhotoTaken] con la ruta absoluta del archivo guardado,
 * o con null si el usuario canceló.
 */
@Composable
expect fun rememberCameraCaptureLauncher(
    onPhotoTaken: (path: String?) -> Unit
): CameraCaptureLauncher
