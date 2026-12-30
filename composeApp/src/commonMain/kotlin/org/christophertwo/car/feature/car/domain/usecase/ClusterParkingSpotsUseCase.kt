package org.christophertwo.car.feature.car.domain.usecase

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import org.christophertwo.car.feature.car.domain.model.SpotCluster
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

class ClusterParkingSpotsUseCase {

    operator fun invoke(
        spots: List<ParkingSpot>,
        zoom: Double,
        referenceLatitude: Double,
    ): List<SpotCluster> {
        if (spots.isEmpty()) return emptyList()

        val latitudeRadians = referenceLatitude * PI / 180.0
        val metersPerDp = 78_271.5 * max(cos(latitudeRadians), 0.1) / 2.0.pow(zoom)
        val clusterRadiusMeters = CLUSTER_RADIUS_DP * metersPerDp

        val clusters = mutableListOf<MutableList<ParkingSpot>>()
        for (spot in spots) {
            val existing = clusters.firstOrNull { cluster ->
                haversineMeters(
                    spot.latitude,
                    spot.longitude,
                    cluster.averageLatitude(),
                    cluster.averageLongitude(),
                ) <= clusterRadiusMeters
            }
            if (existing != null) {
                existing.add(spot)
            } else {
                clusters.add(mutableListOf(spot))
            }
        }

        return clusters.map { cluster ->
            SpotCluster(
                spots = cluster,
                latitude = cluster.averageLatitude(),
                longitude = cluster.averageLongitude(),
            )
        }
    }

    private fun MutableList<ParkingSpot>.averageLatitude(): Double =
        sumOf { spot -> spot.latitude } / size

    private fun MutableList<ParkingSpot>.averageLongitude(): Double =
        sumOf { spot -> spot.longitude } / size

    private fun haversineMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double,
    ): Double {
        val earthRadius = 6_371_000.0
        val dLat = (lat2 - lat1) * PI / 180.0
        val dLon = (lon2 - lon1) * PI / 180.0
        val a = sin(dLat / 2.0).pow(2) +
            cos(lat1 * PI / 180.0) * cos(lat2 * PI / 180.0) * sin(dLon / 2.0).pow(2)
        return 2.0 * earthRadius * asin(min(1.0, sqrt(a)))
    }

    private companion object {
        const val CLUSTER_RADIUS_DP = 64.0
    }
}
