package com.raye.servicedesk.di

import com.raye.servicedesk.data.repository.DataStorePreferencesRepository
import com.raye.servicedesk.data.repository.RoomCarRepository
import com.raye.servicedesk.domain.repository.CarRepository
import com.raye.servicedesk.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCarRepository(impl: RoomCarRepository): CarRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: DataStorePreferencesRepository): PreferencesRepository
}
