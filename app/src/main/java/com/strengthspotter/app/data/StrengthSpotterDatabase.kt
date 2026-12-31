package com.strengthspotter.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [User::class], version = 1, exportSchema = true)
abstract class StrengthSpotterDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var instance: StrengthSpotterDatabase? = null

        fun get(context: Context): StrengthSpotterDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StrengthSpotterDatabase::class.java,
                    "strength_spotter.db"
                ).build().also { instance = it }
            }
    }
}
