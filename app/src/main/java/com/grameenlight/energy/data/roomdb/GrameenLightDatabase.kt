package com.grameenlight.energy.data.roomdb

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ComplaintEntity::class, PoleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GrameenLightDatabase : RoomDatabase() {
    abstract fun complaintDao(): ComplaintDao
    abstract fun poleDao(): PoleDao

    companion object {
        @Volatile
        private var INSTANCE: GrameenLightDatabase? = null

        fun getDatabase(context: Context): GrameenLightDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GrameenLightDatabase::class.java,
                    "grameen_light.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
