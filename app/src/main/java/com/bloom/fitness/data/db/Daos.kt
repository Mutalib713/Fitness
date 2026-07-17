package com.bloom.fitness.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert
    suspend fun insert(log: WorkoutLog): Long

    @Query("SELECT * FROM workout_log ORDER BY epochDay DESC, id DESC")
    fun all(): Flow<List<WorkoutLog>>

    @Query("SELECT * FROM workout_log WHERE epochDay = :day")
    fun forDay(day: Long): Flow<List<WorkoutLog>>

    @Query("SELECT DISTINCT challengeDay FROM workout_log WHERE challengeDay > 0")
    fun completedChallengeDays(): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM workout_log")
    fun totalWorkouts(): Flow<Int>

    @Query("SELECT DISTINCT epochDay FROM workout_log ORDER BY epochDay DESC")
    fun activeDays(): Flow<List<Long>>
}

@Dao
interface WaterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: WaterLog)

    @Query("SELECT * FROM water_log WHERE epochDay = :day")
    fun forDay(day: Long): Flow<WaterLog?>

    @Query("SELECT * FROM water_log ORDER BY epochDay DESC LIMIT 30")
    fun recent(): Flow<List<WaterLog>>
}

@Dao
interface WeightDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WeightEntry)

    @Query("SELECT * FROM weight_entry ORDER BY epochDay ASC")
    fun all(): Flow<List<WeightEntry>>

    @Query("SELECT * FROM weight_entry ORDER BY epochDay DESC LIMIT 1")
    fun latest(): Flow<WeightEntry?>
}

@Dao
interface MealTickDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(tick: MealTick)

    @Query("SELECT * FROM meal_tick WHERE epochDay = :day")
    fun forDay(day: Long): Flow<List<MealTick>>
}
