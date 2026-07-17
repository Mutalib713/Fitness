package com.bloom.fitness.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bloom.fitness.feature.challenge.ChallengeScreen
import com.bloom.fitness.feature.home.MainScreen
import com.bloom.fitness.feature.eat.MealPlanScreen
import com.bloom.fitness.feature.onboarding.OnboardingScreen
import com.bloom.fitness.feature.player.PlayerScreen
import com.bloom.fitness.feature.move.ProgramDetailScreen
import com.bloom.fitness.feature.progress.AddWeightScreen

object Routes {
    const val GATE = "gate"
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"
    const val CHALLENGE = "challenge"
    const val MEAL_PLAN = "mealplan"
    const val ADD_WEIGHT = "addweight"
    fun programDetail(id: String) = "program/$id"
    fun player(id: String, day: Int = 0) = "player/$id?day=$day"
}

@Composable
fun BloomRoot() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.GATE) {

        composable(Routes.GATE) {
            val vm: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            val state by vm.state.collectAsStateWithLifecycle()
            when (state) {
                MainGate.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                MainGate.Onboard -> LaunchedNavigate(nav, Routes.ONBOARDING)
                MainGate.Home -> LaunchedNavigate(nav, Routes.MAIN)
            }
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(onDone = {
                nav.navigate(Routes.MAIN) {
                    popUpTo(Routes.GATE) { inclusive = true }
                }
            })
        }

        composable(Routes.MAIN) { MainScreen(rootNav = nav) }

        composable(Routes.CHALLENGE) {
            ChallengeScreen(
                onBack = { nav.popBackStack() },
                onStartDay = { programId, day -> nav.navigate(Routes.player(programId, day)) }
            )
        }

        composable(Routes.MEAL_PLAN) { MealPlanScreen(onBack = { nav.popBackStack() }) }

        composable(Routes.ADD_WEIGHT) { AddWeightScreen(onBack = { nav.popBackStack() }) }

        composable(
            route = "program/{programId}",
            arguments = listOf(navArgument("programId") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("programId").orEmpty()
            ProgramDetailScreen(
                programId = id,
                onBack = { nav.popBackStack() },
                onStart = { nav.navigate(Routes.player(id, 0)) }
            )
        }

        composable(
            route = "player/{programId}?day={day}",
            arguments = listOf(
                navArgument("programId") { type = NavType.StringType },
                navArgument("day") { type = NavType.IntType; defaultValue = 0 }
            )
        ) {
            PlayerScreen(onFinish = { nav.popBackStack() })
        }
    }
}

@Composable
private fun LaunchedNavigate(
    nav: androidx.navigation.NavController,
    route: String
) {
    androidx.compose.runtime.LaunchedEffect(route) {
        nav.navigate(route) { popUpTo(Routes.GATE) { inclusive = true } }
    }
}
