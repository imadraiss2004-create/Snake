package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ScoreRecord::class], version = 1, exportSchema = false)
abstract class PixelSnakeDatabase : RoomDatabase() {
    abstract fun scoreDao(): ScoreDao

    companion object {
        @Volatile
        private var INSTANCE: PixelSnakeDatabase? = null

        fun getInstance(context: Context): PixelSnakeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PixelSnakeDatabase::class.java,
                    "pixel_snake.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
