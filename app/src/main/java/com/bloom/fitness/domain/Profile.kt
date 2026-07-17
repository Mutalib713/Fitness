package com.bloom.fitness.domain

import kotlinx.serialization.Serializable

/**
 * Biological sex used only for the BMR equation. Bloom is built for women, so
 * [Sex.FEMALE] is the default, but the correct constant is applied either way.
 */
enum class Sex { FEMALE, MALE }

/**
 * How active she is across a normal day, excluding Bloom workouts. Someone who
 * is mostly at home and not working is [SEDENTARY].
 */
enum class ActivityLevel(val factor: Double, val label: String) {
    SEDENTARY(1.2, "Mostly at home / not very active"),
    LIGHT(1.375, "Light activity a few days a week"),
    MODERATE(1.55, "Active most days"),
    HIGH(1.725, "Very active / on my feet all day");

    companion object {
        fun fromName(name: String?): ActivityLevel =
            entries.firstOrNull { it.name == name } ?: SEDENTARY
    }
}

/**
 * The pace of change she wants. Rates are intentionally moderate — Bloom never
 * pushes crash dieting. [GENTLE] ~0.25 kg/week, [STEADY] ~0.5 kg/week.
 */
enum class Goal(val weeklyKg: Double, val label: String) {
    GENTLE(0.25, "Gentle & steady"),
    STEADY(0.5, "Standard weight loss"),
    MAINTAIN(0.0, "Maintain & tone");

    companion object {
        fun fromName(name: String?): Goal =
            entries.firstOrNull { it.name == name } ?: GENTLE
    }
}

/** Focus areas she cares about most; drives which programs are highlighted. */
enum class FocusArea(val label: String) {
    GLUTES("Fuller, rounder glutes"),
    BELLY("Flatter belly / core"),
    FULL_BODY("Full-body toning & fat burn"),
    ARMS("Arms & upper body"),
    POSTURE_CHEST("Chest lift & posture"),
    FACE("Face & jaw");

    companion object {
        fun fromName(name: String?): FocusArea =
            entries.firstOrNull { it.name == name } ?: FULL_BODY
    }
}

@Serializable
data class UserProfile(
    val name: String = "",
    val sex: String = Sex.FEMALE.name,
    val ageYears: Int = 28,
    val heightCm: Double = 165.0,
    val weightKg: Double = 70.0,
    val activity: String = ActivityLevel.SEDENTARY.name,
    val goal: String = Goal.GENTLE.name,
    val focus: List<String> = listOf(FocusArea.FULL_BODY.name),
    val hotClimate: Boolean = true,
    val useMetric: Boolean = true,
    val onboarded: Boolean = false
) {
    val sexEnum get() = if (sex == Sex.MALE.name) Sex.MALE else Sex.FEMALE
    val activityEnum get() = ActivityLevel.fromName(activity)
    val goalEnum get() = Goal.fromName(goal)
    val focusEnum get() = focus.map { FocusArea.fromName(it) }
}
