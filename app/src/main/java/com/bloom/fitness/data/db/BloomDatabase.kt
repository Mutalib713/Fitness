package com.bloom.fitness.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WorkoutLog::class, WaterLog::class, WeightEntry::class, MealTick::class],
    version = 1,
    exportSchema = false
)
abstract class BloomDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun waterDao(): WaterDao
    abstract fun weightDao(): WeightDao
    abstract fun mealTickDao(): MealTickDao

    companion object {
        @Volatile private var INSTANCE: BloomDatabase? = null

        fun get(context: Context): BloomDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BloomDatabase::class.java,
                    "bloom.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
