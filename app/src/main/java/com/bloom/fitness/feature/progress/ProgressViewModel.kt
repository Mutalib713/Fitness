package com.bloom.fitness.feature.progress

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.bloom.fitness.BloomViewModel
import com.bloom.fitness.data.db.WeightEntry
import com.bloom.fitness.data.db.WorkoutLog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProgressUiState(
    val entries: List<WeightEntry> = emptyList(),
    val latest: Double? = null,
    val startWeight: Double? = null,
    val workouts: List<WorkoutLog> = emptyList(),
    val totalMinutes: Int = 0,
    val totalKcal: Int = 0
)

class ProgressViewModel(app: Application) : BloomViewModel(app) {

    val state = combine(repo.weightEntries(), repo.allWorkouts) { entries, workouts ->
        ProgressUiState(
            entries = entries,
            latest = entries.lastOrNull()?.weightKg,
            startWeight = entries.firstOrNull()?.weightKg,
            workouts = workouts.take(30),
            totalMinutes = workouts.sumOf { it.minutes },
            totalKcal = workouts.sumOf { it.kcal }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressUiState())

    fun addWeight(kg: Double, onSaved: () -> Unit) {
        viewModelScope.launch {
            repo.addWeight(kg)
            onSaved()
        }
    }

    suspend fun currentWeightGuess(): Double =
        repo.latestWeight().first()?.weightKg ?: repo.profile.first().weightKg
}
