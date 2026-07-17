package com.bloom.fitness.feature.eat

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.bloom.fitness.BloomViewModel
import com.bloom.fitness.data.content.MacroTotals
import com.bloom.fitness.data.content.MealPlan
import com.bloom.fitness.data.today
import com.bloom.fitness.domain.NutritionTargets
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MealRow(
    val slot: String,
    val foods: String,
    val totals: MacroTotals,
    val done: Boolean
)

data class EatUiState(
    val loading: Boolean = true,
    val targets: NutritionTargets? = null,
    val waterGlasses: Int = 0,
    val waterGoal: Int = 8,
    val planName: String = "",
    val planDayNumber: Int = 1,
    val meals: List<MealRow> = emptyList(),
    val eaten: MacroTotals = MacroTotals(),
    val dayTotal: MacroTotals = MacroTotals()
)

class EatViewModel(app: Application) : BloomViewModel(app) {

    val state = combine(
        repo.profile,
        repo.settings,
        repo.waterToday(),
        repo.mealTicksToday()
    ) { profile, settings, water, ticks ->
        val targets = repo.targets(profile)
        val plan = repo.content.mealPlans.firstOrNull { it.id == settings.mealPlanId }
            ?: repo.content.mealPlans.firstOrNull()
        val dayIndex = ((today() % 7).toInt() + 7) % 7 + 1
        val planDay = plan?.days?.firstOrNull { it.day == dayIndex } ?: plan?.days?.firstOrNull()

        val rows = planDay?.meals?.map { m ->
            MealRow(
                slot = m.slot,
                foods = m.items.mapNotNull { repo.content.food(it.foodId)?.name }.joinToString(", "),
                totals = repo.content.mealTotals(m),
                done = ticks.any { it.slot == m.slot && it.done }
            )
        } ?: emptyList()

        EatUiState(
            loading = false,
            targets = targets,
            waterGlasses = water?.glasses ?: 0,
            waterGoal = targets.waterGlasses,
            planName = plan?.name ?: "",
            planDayNumber = dayIndex,
            meals = rows,
            eaten = rows.filter { it.done }.fold(MacroTotals()) { a, r -> a + r.totals },
            dayTotal = rows.fold(MacroTotals()) { a, r -> a + r.totals }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EatUiState())

    fun toggleMeal(slot: String, done: Boolean) {
        viewModelScope.launch { repo.setMealTick(slot, done) }
    }

    fun addGlass(current: Int, goal: Int) {
        viewModelScope.launch { repo.setWater(current + 1, goal) }
    }

    fun removeGlass(current: Int, goal: Int) {
        viewModelScope.launch { repo.setWater((current - 1).coerceAtLeast(0), goal) }
    }

    fun mealPlan(): MealPlan? = repo.content.mealPlans.firstOrNull()

    fun foodsByCategory() = repo.content.foodsByCategory()

    fun dayTotals(day: com.bloom.fitness.data.content.MealPlanDay) = repo.content.dayTotals(day)

    fun mealTotals(meal: com.bloom.fitness.data.content.Meal) = repo.content.mealTotals(meal)

    fun foodName(id: String) = repo.content.food(id)?.name ?: id
}
