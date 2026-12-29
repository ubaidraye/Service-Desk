package com.raye.servicedesk.data.repository

import com.raye.servicedesk.data.local.dao.CarDao
import com.raye.servicedesk.data.mapper.CarMapper
import com.raye.servicedesk.data.seed.SampleCarsProvider
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.repository.CarRepository
import com.raye.servicedesk.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomCarRepository @Inject constructor(
    private val dao: CarDao,
    private val preferencesRepository: PreferencesRepository
) : CarRepository {
    override val cars: Flow<List<ServiceCar>> = dao.observeAll().map { entities ->
        entities.map(CarMapper::toDomain)
    }

    override suspend fun getAllCars(): List<ServiceCar> =
        dao.getAll().map(CarMapper::toDomain)

    override suspend fun upsert(car: ServiceCar) {
        dao.upsert(CarMapper.toEntity(car))
    }

    override suspend fun upsertAll(cars: List<ServiceCar>) {
        dao.upsertAll(cars.map(CarMapper::toEntity))
    }

    override suspend fun deleteById(id: String) {
        dao.deleteById(id)
    }

    override suspend fun replaceAll(cars: List<ServiceCar>) {
        dao.replaceAll(cars.map(CarMapper::toEntity))
    }

    override suspend fun seedIfEmpty() {
        // Single-pass seed: check both the hasSeeded flag and DB emptiness in one pass.
        // If already seeded, return immediately without touching the database.
        val prefs = preferencesRepository.preferences.first()
        if (prefs.hasSeeded) return

        // Only hit the DB if we haven't seeded yet.
        if (dao.count() == 0) {
            dao.upsertAll(SampleCarsProvider.buildSamples().map(CarMapper::toEntity))
        }
        preferencesRepository.setHasSeeded(true)
    }

    override suspend fun clearSamples() {
        dao.deleteSamples()
    }
}
