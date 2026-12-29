package com.animewalls.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AnimeWallsDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var instance: AnimeWallsDatabase? = null

        fun getInstance(context: Context): AnimeWallsDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnimeWallsDatabase::class.java,
                    "animewalls.db"
                ).build().also { instance = it }
            }
        }
    }
}
