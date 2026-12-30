package org.christophertwo.car.feature.widget

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.christophertwo.car.core.common.MAPLIBRE_STYLE_URL
import org.maplibre.compose.MaplibreComposable
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.expression.dsl.const
import org.maplibre.compose.layer.CircleLayer
import org.maplibre.compose.map.DefaultMapRuntime
import org.maplibre.compose.source.GeoJsonData
import org.maplibre.compose.source.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import java.io.File
import java.io.FileOutputStream
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

internal object ParkSpotWidgetMapGenerator {
    private const val TAG = "ParkSpotWidgetMap"
    private const val SNAPSHOT_WIDTH_DP = 280
    private const val SNAPSHOT_HEIGHT_DP = 120

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var generationJob: Job? = null
    private var activeSignature: String? = null

    fun cancel() {
        generationJob?.cancel()
        generationJob = null
        activeSignature = null
    }

    fun request(context: Context, state: ParkSpotWidgetState) {
        val appContext = context.applicationContext
        val signature = state.mapSignature()
        val mapFile = ParkSpotWidgetStore.mapFile(appContext)
        if (mapFile.exists() && ParkSpotWidgetStore.mapSignature(appContext) == signature) {
            return
        }
        if (generationJob?.isActive == true && activeSignature == signature) {
            return
        }

        generationJob?.cancel()
        activeSignature = signature
        generationJob = scope.launch {
            try {
                val image = withTimeoutOrNull(25_000L) { captureSnapshot(state) }
                    ?: error("Tiempo agotado generando el mapa del widget")
                val bitmap = image.asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, true)
                withContext(Dispatchers.IO) {
                    val tempFile = File(appContext.cacheDir, "parkspot_widget_map_tmp.png")
                    FileOutputStream(tempFile).use { output ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
                    }
                    val destination = ParkSpotWidgetStore.mapFile(appContext)
                    destination.parentFile?.mkdirs()
                    if (destination.exists()) destination.delete()
                    if (!tempFile.renameTo(destination)) {
                        tempFile.copyTo(destination, overwrite = true)
                        tempFile.delete()
                    }
                    ParkSpotWidgetStore.setMapSignature(appContext, signature)
                }
                ParkSpotWidgetProvider.refreshAllWidgets(appContext)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                Log.w(TAG, "No se pudo generar la vista previa del mapa", error)
            } finally {
                if (activeSignature == signature) {
                    activeSignature = null
                }
            }
        }
    }

    private suspend fun captureSnapshot(state: ParkSpotWidgetState): ImageBitmap {
        val camera = computeCamera(state)
        val snapshotter = DefaultMapRuntime.instance.createSnapshotter(
            baseStyle = BaseStyle.Uri(MAPLIBRE_STYLE_URL),
            content = {
                WidgetMapLayers(
                    carLat = state.latitude,
                    carLon = state.longitude,
                    userLat = state.userLatitude,
                    userLon = state.userLongitude,
                )
            },
        )
        return try {
            snapshotter.capture(
                size = DpSize(SNAPSHOT_WIDTH_DP.dp, SNAPSHOT_HEIGHT_DP.dp),
            ) {
                cameraPosition = CameraPosition(
                    center = Position(latitude = camera.latitude, longitude = camera.longitude),
                    zoom = camera.zoom,
                    bearing = 0.0,
                    pitch = 0.0,
                )
                density = Density(2f)
            }
        } finally {
            snapshotter.close()
        }
    }

    @Composable
    @MaplibreComposable
    private fun WidgetMapLayers(
        carLat: Double,
        carLon: Double,
        userLat: Double?,
        userLon: Double?,
    ) {
        val carSource = rememberGeoJsonSource(
            GeoJsonData.JsonString(pointFeatureCollection(carLat, carLon)),
        )
        CircleLayer(id = "parkspot-widget-car", source = carSource) {
            radius = const(13.dp)
            color = const(Color(0xFFFFB0A3))
            strokeWidth = const(3.dp)
            strokeColor = const(Color(0xFFFFF1ED))
        }

        if (userLat != null && userLon != null) {
            val userSource = rememberGeoJsonSource(
                GeoJsonData.JsonString(pointFeatureCollection(userLat, userLon)),
            )
            CircleLayer(id = "parkspot-widget-user", source = userSource) {
                radius = const(7.dp)
                color = const(Color(0xFF5BD5FA))
                strokeWidth = const(2.dp)
                strokeColor = const(Color(0xFFFFF1ED))
            }
        }
    }

    private fun pointFeatureCollection(latitude: Double, longitude: Double): String {
        return """{"type":"FeatureCollection","features":[{"type":"Feature","properties":{},"geometry":{"type":"Point","coordinates":[$longitude,$latitude]}}]}"""
    }

    private data class WidgetCamera(
        val latitude: Double,
        val longitude: Double,
        val zoom: Double,
    )

    private fun computeCamera(state: ParkSpotWidgetState): WidgetCamera {
        val userLat = state.userLatitude
        val userLon = state.userLongitude
        if (userLat != null && userLon != null) {
            val distance = haversineMeters(state.latitude, state.longitude, userLat, userLon)
            if (distance in 40.0..1_500.0) {
                val zoom = when {
                    distance <= 150.0 -> 16.2
                    distance <= 350.0 -> 15.3
                    distance <= 700.0 -> 14.3
                    else -> 13.3
                }
                return WidgetCamera(
                    latitude = (state.latitude + userLat) / 2.0,
                    longitude = (state.longitude + userLon) / 2.0,
                    zoom = zoom,
                )
            }
        }
        return WidgetCamera(
            latitude = state.latitude,
            longitude = state.longitude,
            zoom = 16.2,
        )
    }

    internal fun haversineMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double,
    ): Double {
        val earthRadius = 6_371_000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * earthRadius * asin(min(1.0, sqrt(a)))
    }
}
