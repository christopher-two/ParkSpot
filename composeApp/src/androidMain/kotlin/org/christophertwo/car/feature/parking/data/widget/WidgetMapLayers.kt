package org.christophertwo.car.feature.parking.data.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.maplibre.compose.MaplibreComposable
import org.maplibre.compose.expression.dsl.const
import org.maplibre.compose.layer.CircleLayer
import org.maplibre.compose.source.GeoJsonData
import org.maplibre.compose.source.rememberGeoJsonSource

@Composable
@MaplibreComposable
internal fun WidgetMapLayers(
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
