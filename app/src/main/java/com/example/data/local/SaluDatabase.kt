package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProgressEntity::class,
        UserProfileEntity::class,
        LeagueEntryEntity::class,
        LeagueMetaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SaluDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
    abstract fun profileDao(): ProfileDao
    abstract fun leagueDao(): LeagueDao

    companion object {
        @Volatile
        private var INSTANCE: SaluDatabase? = null

        fun getInstance(context: Context): SaluDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaluDatabase::class.java,
                    "salulearn_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
