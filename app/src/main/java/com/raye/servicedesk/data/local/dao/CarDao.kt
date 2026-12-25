package com.raye.servicedesk.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.raye.servicedesk.data.local.entity.CarEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CarDao {
    @Query("SELECT * FROM service_cars ORDER BY timeIn ASC")
    fun observeAll(): Flow<List<CarEntity>>

    @Query("SELECT * FROM service_cars ORDER BY timeIn ASC")
    suspend fun getAll(): List<CarEntity>

    @Query("SELECT COUNT(*) FROM service_cars")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(car: CarEntity)

    @Upsert
    suspend fun upsertAll(cars: List<CarEntity>)

    @Query("DELETE FROM service_cars WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM service_cars WHERE isSample = 1")
    suspend fun deleteSamples()

    @Query("DELETE FROM service_cars")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(cars: List<CarEntity>) {
        deleteAll()
        if (cars.isNotEmpty()) upsertAll(cars)
    }
}
