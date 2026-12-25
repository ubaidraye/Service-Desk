package com.raye.servicedesk.di

import android.content.Context
import androidx.room.Room
import com.raye.servicedesk.data.local.ServiceDeskDatabase
import com.raye.servicedesk.data.repository.DataStorePreferencesRepository
import com.raye.servicedesk.data.repository.RoomCarRepository
import com.raye.servicedesk.domain.repository.CarRepository
import com.raye.servicedesk.domain.repository.PreferencesRepository
import com.raye.servicedesk.domain.usecase.ComputeWorkshopStatsUseCase
import com.raye.servicedesk.domain.usecase.CsvImportExportUseCase
import com.raye.servicedesk.domain.usecase.FilterAndSortCarsUseCase
import com.raye.servicedesk.domain.usecase.FormatCustomerMessageUseCase

class AppContainer(context: Context) {
    private val database: ServiceDeskDatabase = Room.databaseBuilder(
        context.applicationContext,
        ServiceDeskDatabase::class.java,
        "service_desk.db"
    ).build()

    val carRepository: CarRepository = RoomCarRepository(database.carDao())
    val preferencesRepository: PreferencesRepository = DataStorePreferencesRepository(context.applicationContext)

    val filterAndSortCarsUseCase = FilterAndSortCarsUseCase()
    val computeWorkshopStatsUseCase = ComputeWorkshopStatsUseCase()
    val csvImportExportUseCase = CsvImportExportUseCase()
    val formatCustomerMessageUseCase = FormatCustomerMessageUseCase()
}
