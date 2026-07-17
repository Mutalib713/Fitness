package com.bloom.fitness.domain

import kotlin.math.roundToInt

/**
 * Estimates calories burned by a workout using the MET (Metabolic Equivalent of
 * Task) method: kcal = MET * weightKg * hours. MET values follow the Compendium
 * of Physical Activities categories.
 */
object CalorieEstimator {

    /** Rough MET by workout intensity so every program can estimate burn. */
    fun metFor(intensity: Intensity): Double = when (intensity) {
        Intensity.GENTLE -> 3.0      // yoga, stretching, mobility
        Intensity.MODERATE -> 5.0    // toning calisthenics, glute work
        Intensity.VIGOROUS -> 8.0    // HIIT, cardio, full-body burn
    }

    fun kcal(weightKg: Double, intensity: Intensity, minutes: Int): Int {
        val hours = minutes / 60.0
        return (metFor(intensity) * weightKg * hours).roundToInt()
    }

    enum class Intensity { GENTLE, MODERATE, VIGOROUS }
}
