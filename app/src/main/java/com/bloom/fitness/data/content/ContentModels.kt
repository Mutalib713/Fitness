package com.bloom.fitness.data.content

import kotlinx.serialization.Serializable

// ---- Nutrition content (loaded from assets/foods.json & meal_plans.json) ----------

@Serializable
data class FoodItem(
    val id: String,
    val name: String,
    val local: String = "",
    val category: String = "Other",
    val serving: String = "1 serving",
    val grams: Int = 100,
    val kcal: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0
)

@Serializable
data class FoodsFile(val foods: List<FoodItem>)

@Serializable
data class MealItemRef(val foodId: String, val qty: Double = 1.0)

@Serializable
data class Meal(val slot: String, val items: List<MealItemRef>)

@Serializable
data class MealPlanDay(val day: Int, val meals: List<Meal>)

@Serializable
data class MealPlan(
    val id: String,
    val name: String,
    val description: String = "",
    val days: List<MealPlanDay>
)

@Serializable
data class MealPlansFile(val plans: List<MealPlan>)

// ---- Workout content (loaded from assets/exercises.json, programs.json, challenge.json)

@Serializable
data class Exercise(
    val id: String,
    val name: String,
    val category: String = "Full Body",
    val muscles: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    /** Key into the coach animation library; falls back to a generic loop. */
    val anim: String = "generic",
    /** "reps" or "time". */
    val mode: String = "time",
    val intensity: String = "MODERATE",
    val tip: String = ""
)

@Serializable
data class ExercisesFile(val exercises: List<Exercise>)

@Serializable
data class ProgramStep(
    val exerciseId: String,
    /** Seconds when mode=time, or rep count when mode=reps. */
    val value: Int = 30,
    val restSec: Int = 15
)

@Serializable
data class Program(
    val id: String,
    val name: String,
    val focus: String = "FULL_BODY",
    val level: String = "Beginner",
    val intensity: String = "MODERATE",
    val description: String = "",
    val steps: List<ProgramStep> = emptyList()
)

@Serializable
data class ProgramsFile(val programs: List<Program>)

@Serializable
data class ChallengeDay(
    val day: Int,
    /** A program id, or empty for a rest day. */
    val programId: String = "",
    val title: String = "",
    val kind: String = "workout" // workout | rest | stretch
)

@Serializable
data class ChallengeFile(
    val id: String,
    val name: String,
    val days: List<ChallengeDay>
)
