package com.bloom.fitness.feature.eat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.bloom.fitness.ui.Routes
import com.bloom.fitness.ui.components.BloomCard
import com.bloom.fitness.ui.components.GradientCard
import com.bloom.fitness.ui.components.SectionTitle
import com.bloom.fitness.ui.components.StatBar
import com.bloom.fitness.ui.theme.BloomGradients
import com.bloom.fitness.ui.theme.CarbColor
import com.bloom.fitness.ui.theme.FatColor
import com.bloom.fitness.ui.theme.ProteinColor
import com.bloom.fitness.ui.theme.WaterColor
import androidx.compose.ui.graphics.Color

@Composable
fun EatTab(rootNav: NavController) {
    val vm: EatViewModel = viewModel()
    val s by vm.state.collectAsStateWithLifecycle()
    val t = s.targets

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Eat well", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Diet does most of the work. Small, steady choices.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        if (t != null) {
            GradientCard(BloomGradients.coral) {
                Text("Daily target", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Text("${t.calorieTarget} kcal", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Protein ${t.proteinG}g • Carbs ${t.carbsG}g • Fat ${t.fatG}g", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Text("Water ${t.waterGlasses} glasses (${t.waterMl} ml)", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
            Spacer(Modifier.height(16.dp))
            BloomCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Eaten so far", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${s.eaten.kcal} / ${t.calorieTarget} kcal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                StatBar("Protein", "${s.eaten.protein} / ${t.proteinG} g", frac(s.eaten.protein, t.proteinG), ProteinColor)
                Spacer(Modifier.height(6.dp))
                StatBar("Carbs", "${s.eaten.carbs} / ${t.carbsG} g", frac(s.eaten.carbs, t.carbsG), CarbColor)
                Spacer(Modifier.height(6.dp))
                StatBar("Fat", "${s.eaten.fat} / ${t.fatG} g", frac(s.eaten.fat, t.fatG), FatColor)
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Today's meals")
            Spacer(Modifier.weight(1f))
            Text("Day ${s.planDayNumber}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        s.meals.forEach { row ->
            BloomCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(row.slot, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(row.foods, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text("${row.totals.kcal} kcal • ${row.totals.protein}g protein", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Checkbox(checked = row.done, onCheckedChange = { vm.toggleMeal(row.slot, it) })
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { rootNav.navigate(Routes.MEAL_PLAN) }, modifier = Modifier.fillMaxWidth()) {
            Text("View full 7-day plan")
        }

        Spacer(Modifier.height(16.dp))
        BloomCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Water 💧 ${s.waterGlasses} / ${s.waterGoal}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Every glass counts.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { vm.removeGlass(s.waterGlasses, s.waterGoal) }) { Text("−") }
                Spacer(Modifier.height(0.dp))
                Button(onClick = { vm.addGlass(s.waterGlasses, s.waterGoal) }, modifier = Modifier.padding(start = 8.dp)) { Text("+") }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Bloom offers general wellness guidance, not medical advice. If you have a health condition, check with a doctor.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlanScreen(onBack: () -> Unit) {
    val vm: EatViewModel = viewModel()
    val plan = vm.mealPlan()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(plan?.name ?: "Meal plan") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text(plan?.description ?: "", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            plan?.days?.forEach { day ->
                val totals = vm.dayTotals(day)
                BloomCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Day ${day.day}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${totals.kcal} kcal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Text("P ${totals.protein}g • C ${totals.carbs}g • F ${totals.fat}g", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    day.meals.forEach { meal ->
                        val mt = vm.mealTotals(meal)
                        Spacer(Modifier.height(4.dp))
                        Text("${meal.slot} — ${mt.kcal} kcal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            meal.items.joinToString(", ") { vm.foodName(it.foodId) },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun frac(a: Int, b: Int): Float = if (b <= 0) 0f else (a.toFloat() / b).coerceIn(0f, 1f)
