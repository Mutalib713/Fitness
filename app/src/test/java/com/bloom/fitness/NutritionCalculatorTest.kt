package com.bloom.fitness

import com.bloom.fitness.domain.ActivityLevel
import com.bloom.fitness.domain.Goal
import com.bloom.fitness.domain.NutritionCalculator
import com.bloom.fitness.domain.Sex
import com.bloom.fitness.domain.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class NutritionCalculatorTest {

    private fun profile(
        weight: Double = 70.0,
        height: Double = 165.0,
        age: Int = 28,
        activity: ActivityLevel = ActivityLevel.SEDENTARY,
        goal: Goal = Goal.GENTLE
    ) = UserProfile(
        sex = Sex.FEMALE.name,
        ageYears = age,
        heightCm = height,
        weightKg = weight,
        activity = activity.name,
        goal = goal.name,
        hotClimate = true
    )

    @Test
    fun bmr_matches_mifflin_st_jeor_for_women() {
        // 10*70 + 6.25*165 - 5*28 - 161 = 1430.25
        assertEquals(1430, NutritionCalculator.bmr(profile()).toInt())
    }

    @Test
    fun typical_user_gets_sensible_targets() {
        val t = NutritionCalculator.targets(profile())
        assertEquals(1441, t.calorieTarget)
        assertTrue(t.proteinG in 100..120)
        assertTrue(t.waterGlasses in 8..14)
    }

    @Test
    fun never_prescribes_below_safe_floor() {
        val t = NutritionCalculator.targets(
            profile(weight = 48.0, height = 155.0, age = 24, goal = Goal.STEADY)
        )
        assertTrue("calories must respect the floor", t.calorieTarget >= NutritionCalculator.FEMALE_CALORIE_FLOOR)
        assertTrue("floor flag should be set", t.flooredForSafety)
    }

    @Test
    fun macros_reconcile_with_calorie_target() {
        for (w in listOf(48.0, 60.0, 70.0, 95.0)) {
            val t = NutritionCalculator.targets(profile(weight = w))
            val macroCals = t.proteinG * 4 + t.carbsG * 4 + t.fatG * 9
            assertTrue(
                "macros ($macroCals) should reconcile with target (${t.calorieTarget})",
                abs(macroCals - t.calorieTarget) <= 20
            )
        }
    }

    @Test
    fun deficit_is_capped_so_it_is_never_aggressive() {
        val t = NutritionCalculator.targets(profile(goal = Goal.STEADY))
        val tdee = NutritionCalculator.tdee(profile(goal = Goal.STEADY))
        // Target should never be more than 25% below TDEE.
        assertTrue(t.calorieTarget >= tdee * 0.75 - 1)
    }
}
