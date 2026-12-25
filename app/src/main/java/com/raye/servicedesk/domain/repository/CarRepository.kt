package com.raye.servicedesk.domain.repository

import com.raye.servicedesk.domain.model.ServiceCar
import kotlinx.coroutines.flow.Flow

interface CarRepository {
    val cars: Flow<List<ServiceCar>>
    suspend fun getAllCars(): List<ServiceCar>
    suspend fun upsert(car: ServiceCar)
    suspend fun upsertAll(cars: List<ServiceCar>)
    suspend fun deleteById(id: String)
    suspend fun replaceAll(cars: List<ServiceCar>)
    suspend fun seedIfEmpty()
    suspend fun clearSamples()
}
