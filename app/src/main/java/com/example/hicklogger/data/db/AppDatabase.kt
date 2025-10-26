package com.example.hicklogger.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.hicklogger.data.dao.HikeDao
import com.example.hicklogger.data.entity.Hike
import com.example.hicklogger.data.entity.Observation
import com.example.hikingobservation.data.ObservationDao

@Database(
    entities = [Hike::class, Observation::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun hikeDao(): HikeDao
    abstract fun observationDao(): ObservationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hike_db"
                )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
