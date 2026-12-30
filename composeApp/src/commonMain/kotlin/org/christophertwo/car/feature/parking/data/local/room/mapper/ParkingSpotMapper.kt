package org.christophertwo.car.feature.parking.data.local.room.mapper

import kotlinx.datetime.LocalDateTime
import org.christophertwo.car.feature.parking.data.local.room.entity.ParkingSpotEntity
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot

object ParkingSpotMapper {

    fun toDomain(entity: ParkingSpotEntity): ParkingSpot = ParkingSpot(
        id = entity.id,
        latitude = entity.latitude,
        longitude = entity.longitude,
        photoPaths = if (entity.photoPaths.isBlank()) emptyList() else entity.photoPaths.split("|"),
        savedAt = LocalDateTime.parse(entity.savedAt),
        note = entity.note,
        isActive = entity.isActive == 1,
        parkUntil = entity.parkUntil?.let { LocalDateTime.parse(it) },
    )

    fun toEntity(spot: ParkingSpot): ParkingSpotEntity = ParkingSpotEntity(
        id = spot.id,
        latitude = spot.latitude,
        longitude = spot.longitude,
        photoPaths = spot.photoPaths.joinToString("|"),
        savedAt = spot.savedAt.toString(),
        note = spot.note,
        isActive = if (spot.isActive) 1 else 0,
        parkUntil = spot.parkUntil?.toString(),
    )
}
