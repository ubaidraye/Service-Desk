package com.raye.servicedesk.di

import com.raye.servicedesk.domain.usecase.ComputeWorkshopStatsUseCase
import com.raye.servicedesk.domain.usecase.CsvImportExportUseCase
import com.raye.servicedesk.domain.usecase.FilterAndSortCarsUseCase
import com.raye.servicedesk.domain.usecase.FormatCustomerMessageUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideFilterAndSortCarsUseCase(): FilterAndSortCarsUseCase =
        FilterAndSortCarsUseCase()

    @Provides
    fun provideComputeWorkshopStatsUseCase(): ComputeWorkshopStatsUseCase =
        ComputeWorkshopStatsUseCase()

    @Provides
    fun provideCsvImportExportUseCase(): CsvImportExportUseCase =
        CsvImportExportUseCase()

    @Provides
    fun provideFormatCustomerMessageUseCase(): FormatCustomerMessageUseCase =
        FormatCustomerMessageUseCase()
}
