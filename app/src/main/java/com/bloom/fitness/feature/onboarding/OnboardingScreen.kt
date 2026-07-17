package com.bloom.fitness.feature.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bloom.fitness.domain.ActivityLevel
import com.bloom.fitness.domain.FocusArea
import com.bloom.fitness.domain.Goal
import com.bloom.fitness.domain.UserProfile
import com.bloom.fitness.ui.components.GradientCard
import com.bloom.fitness.ui.components.PrimaryButton
import com.bloom.fitness.ui.components.SecondaryButton
import com.bloom.fitness.ui.components.SectionTitle
import com.bloom.fitness.ui.theme.BloomGradients
import androidx.compose.material3.MaterialTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val vm: OnboardingViewModel = viewModel()
    val context = LocalContext.current
    var step by rememberSaveable { mutableStateOf(0) }

    var name by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf(28f) }
    var height by rememberSaveable { mutableStateOf(165f) }
    var weight by rememberSaveable { mutableStateOf(70f) }
    var activity by rememberSaveable { mutableStateOf(ActivityLevel.SEDENTARY.name) }
    var goal by rememberSaveable { mutableStateOf(Goal.GENTLE.name) }
    var focus by rememberSaveable { mutableStateOf(setOf(FocusArea.GLUTES.name, FocusArea.BELLY.name)) }
    var reminderHour by rememberSaveable { mutableStateOf(8f) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    fun buildProfile() = UserProfile(
        name = name.trim(),
        ageYears = age.toInt(),
        heightCm = height.toDouble(),
        weightKg = weight.toDouble(),
        activity = activity,
        goal = goal,
        focus = focus.toList(),
        hotClimate = true,
        useMetric = true
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        when (step) {
            0 -> StepWelcome(name) { name = it }
            1 -> StepBody(age, { age = it }, height, { height = it }, weight, { weight = it }, activity) { activity = it }
            2 -> StepGoals(goal, { goal = it }, focus) { focus = it }
            else -> StepReminder(reminderHour, { reminderHour = it }, vm.preview(buildProfile()))
        }

        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (step > 0) {
                SecondaryButton("Back", { step-- }, Modifier.weight(1f))
            }
            if (step < 3) {
                PrimaryButton(
                    "Continue",
                    { step++ },
                    Modifier.weight(1f),
                    enabled = step != 0 || name.isNotBlank()
                )
            } else {
                PrimaryButton("Start my journey", {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    vm.finish(buildProfile(), reminderHour.toInt(), 0) { onDone() }
                }, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StepWelcome(name: String, onName: (String) -> Unit) {
    Column {
        GradientCard(BloomGradients.hero) {
            Text("Welcome to Bloom 🌸", style = MaterialTheme.typography.headlineMedium, color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Your pocket coach for eating well, moving daily and feeling strong. Everything stays private on your phone.",
                style = MaterialTheme.typography.bodyMedium,
                color = androidx.compose.ui.graphics.Color.White
            )
        }
        Spacer(Modifier.height(24.dp))
        SectionTitle("First, what's your name?")
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onName,
            label = { Text("Your name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StepBody(
    age: Float, onAge: (Float) -> Unit,
    height: Float, onHeight: (Float) -> Unit,
    weight: Float, onWeight: (Float) -> Unit,
    activity: String, onActivity: (String) -> Unit
) {
    Column {
        SectionTitle("A little about you")
        Spacer(Modifier.height(4.dp))
        Text("This lets Bloom calculate your calories and water accurately.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        LabeledSlider("Age", "${age.toInt()} years", age, 16f, 70f, onAge)
        LabeledSlider("Height", "${height.toInt()} cm", height, 140f, 195f, onHeight)
        LabeledSlider("Weight", "${weight.toInt()} kg", weight, 40f, 130f, onWeight)
        Spacer(Modifier.height(8.dp))
        Text("How active are your days?", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        SingleChoiceColumn(
            options = ActivityLevel.entries.map { it.name to it.label },
            selected = activity,
            onSelect = onActivity
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepGoals(
    goal: String, onGoal: (String) -> Unit,
    focus: Set<String>, onFocus: (Set<String>) -> Unit
) {
    Column {
        SectionTitle("Your goal")
        Spacer(Modifier.height(8.dp))
        SingleChoiceColumn(
            options = Goal.entries.map { it.name to it.label },
            selected = goal,
            onSelect = onGoal
        )
        Spacer(Modifier.height(20.dp))
        Text("What do you care about most?", style = MaterialTheme.typography.titleMedium)
        Text("Pick any that matter to you.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FocusArea.entries.forEach { fa ->
                val sel = focus.contains(fa.name)
                FilterChip(
                    selected = sel,
                    onClick = {
                        onFocus(if (sel) focus - fa.name else focus + fa.name)
                    },
                    label = { Text(fa.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = androidx.compose.ui.graphics.Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun StepReminder(hour: Float, onHour: (Float) -> Unit, targets: com.bloom.fitness.domain.NutritionTargets) {
    Column {
        SectionTitle("Daily reminder")
        Spacer(Modifier.height(4.dp))
        Text("When should Bloom nudge you to move?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        LabeledSlider("Reminder time", "%02d:00".format(hour.toInt()), hour, 5f, 21f, onHour)
        Spacer(Modifier.height(20.dp))
        GradientCard(BloomGradients.coral) {
            Text("Your daily targets", style = MaterialTheme.typography.titleMedium, color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("${targets.calorieTarget} kcal  •  ${targets.proteinG}g protein", style = MaterialTheme.typography.bodyLarge, color = androidx.compose.ui.graphics.Color.White)
            Text("${targets.carbsG}g carbs  •  ${targets.fatG}g fat", style = MaterialTheme.typography.bodyMedium, color = androidx.compose.ui.graphics.Color.White)
            Text("${targets.waterGlasses} glasses of water", style = MaterialTheme.typography.bodyMedium, color = androidx.compose.ui.graphics.Color.White)
        }
        Spacer(Modifier.height(8.dp))
        if (targets.flooredForSafety) {
            Text(
                "We kept your calories at a safe, healthy minimum - slow and steady wins.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Bloom gives general wellness guidance, not medical advice.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LabeledSlider(label: String, value: String, v: Float, min: Float, max: Float, onChange: (Float) -> Unit) {
    Column(Modifier.padding(vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = v, onValueChange = onChange, valueRange = min..max)
    }
}

@Composable
private fun SingleChoiceColumn(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (key, label) ->
            val sel = key == selected
            FilterChip(
                selected = sel,
                onClick = { onSelect(key) },
                label = { Text(label) },
                modifier = Modifier.fillMaxWidth(),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = androidx.compose.ui.graphics.Color.White
                )
            )
        }
    }
}
