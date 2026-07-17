package com.bloom.fitness.feature.home

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.bloom.fitness.BloomViewModel
import com.bloom.fitness.data.content.MacroTotals
import com.bloom.fitness.data.content.MealPlanDay
import com.bloom.fitness.data.content.Program
import com.bloom.fitness.data.today
import com.bloom.fitness.domain.NutritionTargets
import com.bloom.fitness.domain.UserProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime

data class HomeUiState(
    val loading: Boolean = true,
    val name: String = "",
    val greeting: String = "Hello",
    val targets: NutritionTargets? = null,
    val waterGlasses: Int = 0,
    val waterGoal: Int = 8,
    val streak: Int = 0,
    val totalWorkouts: Int = 0,
    val nextChallengeDay: Int = 1,
    val todayProgram: Program? = null,
    val todayProgramMinutes: Int = 0,
    val planDay: MealPlanDay? = null,
    val planDayTotals: MacroTotals = MacroTotals(),
    val eatenTotals: MacroTotals = MacroTotals()
)

class HomeViewModel(app: Application) : BloomViewModel(app) {

    private fun greeting(): String {
        val h = LocalTime.now().hour
        return when {
            h < 12 -> "Good morning"
            h < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    private val counters = combine(repo.streak, repo.totalWorkouts, repo.nextChallengeDay) { s, t, n ->
        Triple(s, t, n)
    }

    val state = combine(
        repo.profile,
        repo.settings,
        repo.waterToday(),
        repo.mealTicksToday(),
        counters
    ) { profile, settings, water, ticks, c ->
        val (streak, total, nextDay) = c
        val targets = repo.targets(profile)

        val challengeDay = repo.content.challenge.days.firstOrNull { it.day == nextDay }
        val program = challengeDay?.programId?.let { repo.content.program(it) }

        val plan = repo.content.mealPlans.firstOrNull { it.id == settings.mealPlanId }
            ?: repo.content.mealPlans.firstOrNull()
        val planDayIndex = ((today() % 7).toInt() + 7) % 7 + 1
        val planDay = plan?.days?.firstOrNull { it.day == planDayIndex } ?: plan?.days?.firstOrNull()

        val dayTotals = planDay?.let { repo.content.dayTotals(it) } ?: MacroTotals()
        val eaten = planDay?.meals
            ?.filter { m -> ticks.any { it.slot == m.slot && it.done } }
            ?.fold(MacroTotals()) { acc, m -> acc + repo.content.mealTotals(m) }
            ?: MacroTotals()

        HomeUiState(
            loading = false,
            name = profile.name,
            greeting = greeting(),
            targets = targets,
            waterGlasses = water?.glasses ?: 0,
            waterGoal = targets.waterGlasses,
            streak = streak,
            totalWorkouts = total,
            nextChallengeDay = nextDay,
            todayProgram = program,
            todayProgramMinutes = program?.let { repo.content.programMinutes(it) } ?: 0,
            planDay = planDay,
            planDayTotals = dayTotals,
            eatenTotals = eaten
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun addGlass(current: Int, goal: Int) {
        viewModelScope.launch { repo.setWater(current + 1, goal) }
    }
    fun removeGlass(current: Int, goal: Int) {
        viewModelScope.launch { repo.setWater((current - 1).coerceAtLeast(0), goal) }
    }
}
