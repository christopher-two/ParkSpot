package org.christophertwo.car.feature.parking.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDateTime
import org.christophertwo.car.feature.parking.data.local.dao.ParkingSpotDao
import org.christophertwo.car.feature.parking.data.local.mapper.toDomain
import org.christophertwo.car.feature.parking.data.local.mapper.toEntity
import org.christophertwo.car.feature.parking.domain.model.ParkingSpot
import org.christophertwo.car.feature.parking.domain.repository.ParkingRepository
import org.christophertwo.car.feature.widget.ParkingWidgetService

class ParkingRepositoryImpl(
    private val dao: ParkingSpotDao,
    private val widgetService: ParkingWidgetService,
) : ParkingRepository {

    override suspend fun saveParkingSpot(spot: ParkingSpot): Long {
        val id = dao.insert(spot.toEntity())
        syncWidget()
        return id
    }

    override fun getAllParkingSpots(): Flow<List<ParkingSpot>> {
        return dao.getAll().map { entities -> entities.map { it.toDomain() } }
    }

    override fun getParkingSpotById(id: Long): Flow<ParkingSpot?> {
        return dao.getById(id).map { it?.toDomain() }
    }

    override suspend fun deleteParkingSpot(id: Long) {
        dao.deleteById(id)
        syncWidget()
    }

    override suspend fun markSpotInactive(id: Long) {
        dao.markInactive(id)
        syncWidget()
    }

    override suspend fun updateParkUntil(id: Long, parkUntil: LocalDateTime?) {
        dao.updateParkUntil(id, parkUntil?.toString())
        syncWidget()
    }

    override suspend fun deactivateAllSpots() {
        dao.deactivateAll()
    }

    override suspend fun reactivateParkingSpot(id: Long, savedAt: LocalDateTime) {
        dao.reactivateSpot(id, savedAt.toString())
        syncWidget()
    }

    private suspend fun syncWidget() {
        widgetService.syncActiveSpot(dao.getActive()?.toDomain())
    }
}
