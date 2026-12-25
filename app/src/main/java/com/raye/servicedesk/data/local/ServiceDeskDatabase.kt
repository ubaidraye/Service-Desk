package com.raye.servicedesk.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.raye.servicedesk.data.local.dao.CarDao
import com.raye.servicedesk.data.local.entity.CarEntity

@Database(
    entities = [CarEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ServiceDeskDatabase : RoomDatabase() {
    abstract fun carDao(): CarDao
}
