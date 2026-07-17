package com.bloom.fitness.domain

import kotlin.math.max
import kotlin.math.roundToInt

/** A complete set of daily targets derived from a [UserProfile]. */
data class NutritionTargets(
    val bmr: Int,
    val tdee: Int,
    val calorieTarget: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val waterMl: Int,
    val waterGlasses: Int,
    /** True when the requested deficit was reduced to respect the safe floor. */
    val flooredForSafety: Boolean
)

/**
 * Pure, dependency-free nutrition math. Every number Bloom shows a user is
 * produced here so it can be unit-tested in isolation.
 *
 * Sources of the formulas:
 *  - BMR: Mifflin-St Jeor (1990), the modern standard predictive equation.
 *  - Deficit: 1 kg body fat ≈ 7700 kcal, so a daily deficit of
 *    (weeklyKg * 7700 / 7) yields the target weekly loss.
 *  - Protein: 1.6 g per kg body weight — the upper-practical end for muscle
 *    retention in a deficit, which also supports glute growth.
 *  - Fat: 25% of total calories (min 0.5 g/kg for hormone health).
 *  - Water: ~35 ml per kg body weight, with a hot-climate bump.
 */
object NutritionCalculator {

    /** Never prescribe fewer calories than this for a woman. */
    const val FEMALE_CALORIE_FLOOR = 1200
    const val MALE_CALORIE_FLOOR = 1500

    private const val KCAL_PER_KG_FAT = 7700.0
    private const val GLASS_ML = 250

    fun bmr(profile: UserProfile): Double {
        val base = 10.0 * profile.weightKg + 6.25 * profile.heightCm - 5.0 * profile.ageYears
        return when (profile.sexEnum) {
            Sex.FEMALE -> base - 161.0
            Sex.MALE -> base + 5.0
        }
    }

    fun tdee(profile: UserProfile): Double = bmr(profile) * profile.activityEnum.factor

    fun waterMl(profile: UserProfile): Int {
        val perKg = if (profile.hotClimate) 38.0 else 33.0
        val ml = profile.weightKg * perKg
        // Clamp to a sensible everyday range: 1.5 L .. 4 L.
        return ml.coerceIn(1500.0, 4000.0).roundToInt()
    }

    fun targets(profile: UserProfile): NutritionTargets {
        val bmr = bmr(profile)
        val tdee = tdee(profile)
        val floor = if (profile.sexEnum == Sex.FEMALE) FEMALE_CALORIE_FLOOR else MALE_CALORIE_FLOOR

        val dailyDeficit = profile.goalEnum.weeklyKg * KCAL_PER_KG_FAT / 7.0
        // Also cap the deficit at 25% of TDEE so it is never aggressive.
        val cappedDeficit = dailyDeficit.coerceAtMost(tdee * 0.25)
        val rawTarget = tdee - cappedDeficit

        val flooredTarget = max(rawTarget, floor.toDouble())
        val flooredForSafety = flooredTarget > rawTarget + 0.5
        val calories = flooredTarget.roundToInt()

        // Protein: 1.6 g/kg body weight.
        val proteinG = (1.6 * profile.weightKg).roundToInt()
        // Fat: 25% of calories, but at least 0.5 g/kg for hormone health.
        val fatFromPct = calories * 0.25 / 9.0
        val fatFloor = 0.5 * profile.weightKg
        val fatG = max(fatFromPct, fatFloor).roundToInt()
        // Carbs: whatever calories remain.
        val remaining = calories - proteinG * 4 - fatG * 9
        val carbsG = max(remaining, 0) / 4

        val water = waterMl(profile)
        val glasses = (water.toDouble() / GLASS_ML).roundToInt()

        return NutritionTargets(
            bmr = bmr.roundToInt(),
            tdee = tdee.roundToInt(),
            calorieTarget = calories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            waterMl = water,
            waterGlasses = glasses,
            flooredForSafety = flooredForSafety
        )
    }
}
