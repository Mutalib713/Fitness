package com.bloom.fitness.data

import android.content.Context
import com.bloom.fitness.data.content.ContentRepository
import com.bloom.fitness.data.db.BloomDatabase
import com.bloom.fitness.data.db.MealTick
import com.bloom.fitness.data.db.WaterLog
import com.bloom.fitness.data.db.WeightEntry
import com.bloom.fitness.data.db.WorkoutLog
import com.bloom.fitness.data.prefs.BloomSettings
import com.bloom.fitness.data.prefs.SettingsStore
import com.bloom.fitness.domain.NutritionCalculator
import com.bloom.fitness.domain.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Today's date as an epoch-day Long, used as the key for daily logs. */
fun today(): Long = LocalDate.now().toEpochDay()

class BloomRepository(context: Context) {

    val content = ContentRepository(context)
    private val settingsStore = SettingsStore(context)
    private val db = BloomDatabase.get(context)

    val profile: Flow<UserProfile> = settingsStore.profile
    val settings: Flow<BloomSettings> = settingsStore.settings

    suspend fun saveProfile(p: UserProfile) = settingsStore.saveProfile(p)
    suspend fun updateSettings(s: BloomSettings) = settingsStore.updateSettings(s)

    // ---- Water ---------------------------------------------------------------------
    fun waterToday(): Flow<WaterLog?> = db.waterDao().forDay(today())
    fun waterRecent(): Flow<List<WaterLog>> = db.waterDao().recent()

    suspend fun setWater(glasses: Int, goalGlasses: Int) {
        db.waterDao().upsert(WaterLog(today(), glasses.coerceAtLeast(0), goalGlasses))
    }

    // ---- Weight --------------------------------------------------------------------
    fun weightEntries(): Flow<List<WeightEntry>> = db.weightDao().all()
    fun latestWeight(): Flow<WeightEntry?> = db.weightDao().latest()

    suspend fun addWeight(weightKg: Double, day: Long = today()) {
        db.weightDao().upsert(WeightEntry(day, weightKg))
    }

    // ---- Meals ---------------------------------------------------------------------
    fun mealTicksToday(): Flow<List<MealTick>> = db.mealTickDao().forDay(today())

    suspend fun setMealTick(slot: String, done: Boolean) {
        db.mealTickDao().upsert(MealTick(today(), slot, done))
    }

    // ---- Workouts & challenge ------------------------------------------------------
    val allWorkouts: Flow<List<WorkoutLog>> = db.workoutDao().all()
    val totalWorkouts: Flow<Int> = db.workoutDao().totalWorkouts()
    val completedChallengeDays: Flow<List<Int>> = db.workoutDao().completedChallengeDays()

    suspend fun logWorkout(programId: String, name: String, minutes: Int, kcal: Int, challengeDay: Int = 0) {
        db.workoutDao().insert(
            WorkoutLog(
                epochDay = today(),
                programId = programId,
                name = name,
                minutes = minutes,
                kcal = kcal,
                challengeDay = challengeDay
            )
        )
    }

    /** The next uncompleted challenge day (1..30), or 31 when finished. */
    val nextChallengeDay: Flow<Int> = completedChallengeDays.map { done ->
        (1..30).firstOrNull { it !in done } ?: 31
    }

    /** A streak of consecutive days (ending today or yesterday) with a workout. */
    val streak: Flow<Int> = db.workoutDao().activeDays().map { days ->
        computeStreak(days)
    }

    fun computeStreak(activeDays: List<Long>): Int {
        if (activeDays.isEmpty()) return 0
        val set = activeDays.toHashSet()
        val t = today()
        // The streak is only "live" if there is activity today or yesterday.
        var cursor = when {
            set.contains(t) -> t
            set.contains(t - 1) -> t - 1
            else -> return 0
        }
        var count = 0
        while (set.contains(cursor)) {
            count++
            cursor--
        }
        return count
    }

    /** Targets are always derived from the current profile. */
    fun targets(profile: UserProfile) = NutritionCalculator.targets(profile)
}
