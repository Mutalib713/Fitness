package com.bloom.fitness.feature.onboarding

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.bloom.fitness.BloomViewModel
import com.bloom.fitness.data.prefs.BloomSettings
import com.bloom.fitness.domain.NutritionCalculator
import com.bloom.fitness.domain.NutritionTargets
import com.bloom.fitness.domain.UserProfile
import com.bloom.fitness.notify.ReminderScheduler
import kotlinx.coroutines.launch

class OnboardingViewModel(app: Application) : BloomViewModel(app) {

    fun preview(profile: UserProfile): NutritionTargets = NutritionCalculator.targets(profile)

    fun finish(profile: UserProfile, reminderHour: Int, reminderMinute: Int, onSaved: () -> Unit) {
        viewModelScope.launch {
            repo.saveProfile(profile.copy(onboarded = true))
            val settings = BloomSettings(
                workoutReminderEnabled = true,
                workoutHour = reminderHour,
                workoutMinute = reminderMinute,
                waterReminderEnabled = true
            )
            repo.updateSettings(settings)
            ReminderScheduler.syncAll(
                getApplication(),
                workoutEnabled = true,
                workoutHour = reminderHour,
                workoutMinute = reminderMinute,
                waterEnabled = true
            )
            onSaved()
        }
    }
}
