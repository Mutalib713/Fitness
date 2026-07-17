package com.bloom.fitness.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_log")
data class WorkoutLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val programId: String,
    val name: String,
    val minutes: Int,
    val kcal: Int,
    /** Challenge day 1..30, or 0 if this was a standalone workout. */
    val challengeDay: Int = 0
)

@Entity(tableName = "water_log")
data class WaterLog(
    @PrimaryKey val epochDay: Long,
    val glasses: Int,
    val goalGlasses: Int
)

@Entity(tableName = "weight_entry")
data class WeightEntry(
    @PrimaryKey val epochDay: Long,
    val weightKg: Double
)

@Entity(tableName = "meal_tick", primaryKeys = ["epochDay", "slot"])
data class MealTick(
    val epochDay: Long,
    val slot: String,
    val done: Boolean
)
