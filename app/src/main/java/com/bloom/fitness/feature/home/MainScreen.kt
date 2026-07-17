package com.bloom.fitness.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.bloom.fitness.data.content.MacroTotals
import com.bloom.fitness.feature.eat.EatTab
import com.bloom.fitness.feature.move.MoveTab
import com.bloom.fitness.feature.profile.ProfileTab
import com.bloom.fitness.feature.progress.ProgressTab
import com.bloom.fitness.ui.Routes
import com.bloom.fitness.ui.components.BloomCard
import com.bloom.fitness.ui.components.GradientCard
import com.bloom.fitness.ui.components.PrimaryButton
import com.bloom.fitness.ui.components.ProgressRing
import com.bloom.fitness.ui.components.SectionTitle
import com.bloom.fitness.ui.components.StatBar
import com.bloom.fitness.ui.components.StatTile
import com.bloom.fitness.ui.theme.BloomGradients
import com.bloom.fitness.ui.theme.CarbColor
import com.bloom.fitness.ui.theme.FatColor
import com.bloom.fitness.ui.theme.ProteinColor
import com.bloom.fitness.ui.theme.StreakFlame
import com.bloom.fitness.ui.theme.WaterColor

private data class Tab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun MainScreen(rootNav: NavController) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        Tab("Home", Icons.Filled.Home),
        Tab("Eat", Icons.Outlined.Restaurant),
        Tab("Move", Icons.Outlined.SelfImprovement),
        Tab("Progress", Icons.Outlined.ShowChart),
        Tab("Me", Icons.Filled.Person),
    )
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> HomeTab(rootNav)
                1 -> EatTab(rootNav)
                2 -> MoveTab(rootNav)
                3 -> ProgressTab(rootNav)
                else -> ProfileTab()
            }
        }
    }
}

@Composable
private fun HomeTab(rootNav: NavController) {
    val vm: HomeViewModel = viewModel()
    val s by vm.state.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            "${s.greeting}${if (s.name.isNotBlank()) ", ${s.name}" else ""} 🌸",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text("Let's make today count.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        // Today's workout hero
        GradientCard(BloomGradients.hero) {
            if (s.nextChallengeDay > 30 || s.todayProgram == null) {
                Text("You finished the 30-day challenge! 🎉", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Keep going with any workout you love.", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Browse workouts", { /* switch handled below */ rootNav.navigate(Routes.CHALLENGE) })
            } else {
                Text("Day ${s.nextChallengeDay} of 30", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text(s.todayProgram!!.name, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${s.todayProgramMinutes} min • ${s.todayProgram!!.level}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    "Start today's workout",
                    { rootNav.navigate(Routes.player(s.todayProgram!!.id, s.nextChallengeDay)) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatTile("${s.streak}", "day streak", valueColor = StreakFlame)
            StatTile("${s.totalWorkouts}", "workouts")
            StatTile(if (s.nextChallengeDay > 30) "✓" else "${s.nextChallengeDay}/30", "challenge")
        }

        Spacer(Modifier.height(16.dp))
        // Calories card
        s.targets?.let { t ->
            BloomCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SectionTitle("Today's plate")
                    Text("${s.eatenTotals.kcal} / ${t.calorieTarget} kcal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                StatBar("Protein", "${s.eatenTotals.protein} / ${t.proteinG} g", ratio(s.eatenTotals.protein, t.proteinG), ProteinColor)
                Spacer(Modifier.height(8.dp))
                StatBar("Carbs", "${s.eatenTotals.carbs} / ${t.carbsG} g", ratio(s.eatenTotals.carbs, t.carbsG), CarbColor)
                Spacer(Modifier.height(8.dp))
                StatBar("Fat", "${s.eatenTotals.fat} / ${t.fatG} g", ratio(s.eatenTotals.fat, t.fatG), FatColor)
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Open meal plan", { rootNav.navigate(Routes.MEAL_PLAN) }, Modifier.fillMaxWidth())
            }
        }

        Spacer(Modifier.height(16.dp))
        // Water card
        BloomCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                ProgressRing(
                    progress = if (s.waterGoal > 0) s.waterGlasses.toFloat() / s.waterGoal else 0f,
                    ringColor = WaterColor,
                    modifier = Modifier.size(96.dp),
                    center = {
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                            Text("${s.waterGlasses}", style = MaterialTheme.typography.headlineSmall, color = WaterColor, fontWeight = FontWeight.Bold)
                            Text("/ ${s.waterGoal}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
                Spacer(Modifier.size(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Water 💧", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Tap + each glass you drink.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        androidx.compose.material3.OutlinedButton(onClick = { vm.removeGlass(s.waterGlasses, s.waterGoal) }) { Text("−") }
                        androidx.compose.material3.Button(onClick = { vm.addGlass(s.waterGlasses, s.waterGoal) }) { Text("+ Glass") }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun ratio(a: Int, b: Int): Float = if (b <= 0) 0f else (a.toFloat() / b).coerceIn(0f, 1f)
