package com.lasya.contextmonitor

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Local Room database (health_monitor.db), shared as a single instance across the app
// Room syntax written with help from Claude - see the note in HealthRecord.kt
// reference used: https://developer.android.com/training/data-storage/room

@Database(entities = [HealthRecord::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun healthDao(): HealthDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Returns the shared database instance, creating it on the first use
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "health_monitor.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}