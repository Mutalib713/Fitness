package com.bloom.fitness.feature.move

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.bloom.fitness.coach.CoachAnimation
import com.bloom.fitness.data.content.Program
import com.bloom.fitness.ui.Routes
import com.bloom.fitness.ui.components.BloomCard
import com.bloom.fitness.ui.components.GradientCard
import com.bloom.fitness.ui.components.PrimaryButton
import com.bloom.fitness.ui.components.SectionTitle
import com.bloom.fitness.ui.theme.BloomGradients

@Composable
fun MoveTab(rootNav: NavController) {
    val vm: MoveViewModel = viewModel()
    val nextDay by vm.nextChallengeDay.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Move", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Bodyweight workouts you can do at home.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        GradientCard(BloomGradients.hero) {
            Text("30-Day Bloom Challenge", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(if (nextDay > 30) "Completed! 🎉" else "You're on day $nextDay of 30", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Open challenge", { rootNav.navigate(Routes.CHALLENGE) })
        }

        Spacer(Modifier.height(20.dp))
        SectionTitle("Workouts")
        Spacer(Modifier.height(8.dp))
        vm.programs.forEach { p -> ProgramCard(p, vm.minutes(p)) { rootNav.navigate(Routes.programDetail(p.id)) } }

        Spacer(Modifier.height(12.dp))
        SectionTitle("Warm-up & recovery")
        Spacer(Modifier.height(8.dp))
        vm.warmupAndStretch.forEach { p -> ProgramCard(p, vm.minutes(p)) { rootNav.navigate(Routes.programDetail(p.id)) } }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ProgramCard(p: Program, minutes: Int, onClick: () -> Unit) {
    BloomCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(p.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("$minutes min • ${p.level}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(p.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            Spacer(Modifier.size(8.dp))
            PrimaryButton("Open", onClick)
        }
    }
    Spacer(Modifier.height(10.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramDetailScreen(programId: String, onBack: () -> Unit, onStart: () -> Unit) {
    val vm: MoveViewModel = viewModel()
    val program = vm.program(programId)
    val steps = program?.let { vm.steps(it) } ?: emptyList()
    val firstAnim = steps.firstOrNull { it.second?.category != "Warm-up" }?.second?.anim
        ?: steps.firstOrNull()?.second?.anim ?: "idle"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(program?.name ?: "Workout") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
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
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                CoachAnimation(firstAnim, Modifier.fillMaxSize().padding(12.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(program?.description ?: "", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            program?.let { Text("${vm.minutes(it)} minutes • ${it.steps.size} moves • ${it.level}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
            Spacer(Modifier.height(16.dp))
            SectionTitle("Moves")
            Spacer(Modifier.height(8.dp))
            steps.forEach { (step, ex) ->
                BloomCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp)) {
                    Text(ex?.name ?: step.exerciseId, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    val detail = if (ex?.mode == "reps") "${step.value} reps" else "${step.value} sec"
                    Text("$detail • ${ex?.muscles?.joinToString(", ") ?: ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(8.dp))
            PrimaryButton("Start workout", onStart, Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
        }
    }
}
