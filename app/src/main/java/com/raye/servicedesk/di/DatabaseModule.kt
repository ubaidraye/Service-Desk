package com.raye.servicedesk.di

import android.content.Context
import androidx.room.Room
import com.raye.servicedesk.data.local.ServiceDeskDatabase
import com.raye.servicedesk.data.local.dao.CarDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideServiceDeskDatabase(
        @ApplicationContext context: Context
    ): ServiceDeskDatabase = Room.databaseBuilder(
        context,
        ServiceDeskDatabase::class.java,
        "service_desk.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    @Provides
    fun provideCarDao(database: ServiceDeskDatabase): CarDao = database.carDao()
}
