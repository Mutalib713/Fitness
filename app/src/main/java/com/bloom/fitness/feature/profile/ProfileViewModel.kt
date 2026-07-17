package com.bloom.fitness.feature.profile

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.bloom.fitness.BloomViewModel
import com.bloom.fitness.data.prefs.BloomSettings
import com.bloom.fitness.domain.NutritionTargets
import com.bloom.fitness.domain.UserProfile
import com.bloom.fitness.notify.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val loading: Boolean = true,
    val profile: UserProfile = UserProfile(),
    val settings: BloomSettings = BloomSettings(),
    val targets: NutritionTargets? = null
)

class ProfileViewModel(app: Application) : BloomViewModel(app) {

    val state = combine(repo.profile, repo.settings) { profile, settings ->
        ProfileUiState(false, profile, settings, repo.targets(profile))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun saveProfile(p: UserProfile) {
        viewModelScope.launch { repo.saveProfile(p) }
    }

    fun saveSettings(s: BloomSettings) {
        viewModelScope.launch {
            repo.updateSettings(s)
            ReminderScheduler.syncAll(
                getApplication(),
                s.workoutReminderEnabled,
                s.workoutHour,
                s.workoutMinute,
                s.waterReminderEnabled
            )
        }
    }
}
