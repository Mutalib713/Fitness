package com.bloom.fitness.data.content

import android.content.Context
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

/** Aggregated macros for a meal, day or plan. */
data class MacroTotals(
    val kcal: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fat: Int = 0
) {
    operator fun plus(o: MacroTotals) =
        MacroTotals(kcal + o.kcal, protein + o.protein, carbs + o.carbs, fat + o.fat)
}

/**
 * Loads all bundled content from assets once and keeps it in memory. Everything
 * is offline; there is no network path anywhere in the app.
 */
class ContentRepository(private val appContext: Context) {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    val foods: List<FoodItem> by lazy { readFoods() }
    private val foodsById: Map<String, FoodItem> by lazy { foods.associateBy { it.id } }
    val mealPlans: List<MealPlan> by lazy { readMealPlans() }
    val exercises: List<Exercise> by lazy { readExercises() }
    private val exercisesById: Map<String, Exercise> by lazy { exercises.associateBy { it.id } }
    val programs: List<Program> by lazy { readPrograms() }
    private val programsById: Map<String, Program> by lazy { programs.associateBy { it.id } }
    val challenge: ChallengeFile by lazy { readChallenge() }

    fun food(id: String): FoodItem? = foodsById[id]
    fun exercise(id: String): Exercise? = exercisesById[id]
    fun program(id: String): Program? = programsById[id]

    fun foodsByCategory(): Map<String, List<FoodItem>> = foods.groupBy { it.category }

    fun mealTotals(meal: Meal): MacroTotals =
        meal.items.fold(MacroTotals()) { acc, ref ->
            val f = foodsById[ref.foodId] ?: return@fold acc
            acc + MacroTotals(
                kcal = (f.kcal * ref.qty).roundToInt(),
                protein = (f.protein * ref.qty).roundToInt(),
                carbs = (f.carbs * ref.qty).roundToInt(),
                fat = (f.fat * ref.qty).roundToInt()
            )
        }

    fun dayTotals(day: MealPlanDay): MacroTotals =
        day.meals.fold(MacroTotals()) { acc, m -> acc + mealTotals(m) }

    /** Total workout minutes for a program (exercise time + rest). */
    fun programMinutes(program: Program): Int {
        val seconds = program.steps.sumOf { step ->
            val ex = exercisesById[step.exerciseId]
            val work = if (ex?.mode == "reps") step.value * 3 else step.value // ~3s per rep
            work + step.restSec
        }
        return (seconds / 60.0).roundToInt().coerceAtLeast(1)
    }

    private fun readAsset(name: String): String =
        appContext.assets.open(name).bufferedReader().use { it.readText() }

    private fun readFoods(): List<FoodItem> =
        json.decodeFromString<FoodsFile>(readAsset("foods.json")).foods

    private fun readMealPlans(): List<MealPlan> =
        json.decodeFromString<MealPlansFile>(readAsset("meal_plans.json")).plans

    private fun readExercises(): List<Exercise> =
        json.decodeFromString<ExercisesFile>(readAsset("exercises.json")).exercises

    private fun readPrograms(): List<Program> =
        json.decodeFromString<ProgramsFile>(readAsset("programs.json")).programs

    private fun readChallenge(): ChallengeFile =
        json.decodeFromString<ChallengeFile>(readAsset("challenge.json"))
}
