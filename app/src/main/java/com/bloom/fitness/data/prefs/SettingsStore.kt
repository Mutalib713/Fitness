package com.bloom.fitness.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bloom.fitness.domain.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bloom_settings")

/** App settings and reminder configuration, plus notification prompt state. */
data class BloomSettings(
    val voiceEnabled: Boolean = true,
    val workoutReminderEnabled: Boolean = true,
    val workoutHour: Int = 8,
    val workoutMinute: Int = 0,
    val waterReminderEnabled: Boolean = true,
    val mealPlanId: String = "everyday_ghana"
)

class SettingsStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val PROFILE = stringPreferencesKey("profile_json")
        val VOICE = booleanPreferencesKey("voice_enabled")
        val WORKOUT_REMINDER = booleanPreferencesKey("workout_reminder")
        val WORKOUT_HOUR = intPreferencesKey("workout_hour")
        val WORKOUT_MINUTE = intPreferencesKey("workout_minute")
        val WATER_REMINDER = booleanPreferencesKey("water_reminder")
        val MEAL_PLAN = stringPreferencesKey("meal_plan_id")
    }

    val profile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        prefs[Keys.PROFILE]?.let {
            runCatching { json.decodeFromString<UserProfile>(it) }.getOrNull()
        } ?: UserProfile()
    }

    val settings: Flow<BloomSettings> = context.dataStore.data.map { prefs ->
        BloomSettings(
            voiceEnabled = prefs[Keys.VOICE] ?: true,
            workoutReminderEnabled = prefs[Keys.WORKOUT_REMINDER] ?: true,
            workoutHour = prefs[Keys.WORKOUT_HOUR] ?: 8,
            workoutMinute = prefs[Keys.WORKOUT_MINUTE] ?: 0,
            waterReminderEnabled = prefs[Keys.WATER_REMINDER] ?: true,
            mealPlanId = prefs[Keys.MEAL_PLAN] ?: "everyday_ghana"
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit { it[Keys.PROFILE] = json.encodeToString(profile) }
    }

    suspend fun updateSettings(s: BloomSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VOICE] = s.voiceEnabled
            prefs[Keys.WORKOUT_REMINDER] = s.workoutReminderEnabled
            prefs[Keys.WORKOUT_HOUR] = s.workoutHour
            prefs[Keys.WORKOUT_MINUTE] = s.workoutMinute
            prefs[Keys.WATER_REMINDER] = s.waterReminderEnabled
            prefs[Keys.MEAL_PLAN] = s.mealPlanId
        }
    }
}
