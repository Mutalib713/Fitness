package com.bloom.fitness.feature.progress

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.bloom.fitness.data.db.WeightEntry
import com.bloom.fitness.ui.Routes
import com.bloom.fitness.ui.components.BloomCard
import com.bloom.fitness.ui.components.PrimaryButton
import com.bloom.fitness.ui.components.SectionTitle
import com.bloom.fitness.ui.components.StatTile
import com.bloom.fitness.ui.theme.Rose
import com.bloom.fitness.ui.theme.WaterColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ProgressTab(rootNav: NavController) {
    val vm: ProgressViewModel = viewModel()
    val s by vm.state.collectAsStateWithLifecycle()
    val fmt = remember { DateTimeFormatter.ofPattern("MMM d") }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Your progress", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        BloomCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Weight")
                s.latest?.let { Text("%.1f kg".format(it), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(12.dp))
            if (s.entries.size >= 2) {
                WeightChart(s.entries, Modifier.fillMaxWidth().height(140.dp))
                s.startWeight?.let { start ->
                    val diff = (s.latest ?: start) - start
                    val word = if (diff <= 0) "lost" else "gained"
                    Spacer(Modifier.height(8.dp))
                    Text("You've $word %.1f kg since you started. Keep going!".format(kotlin.math.abs(diff)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Text("Log your weight weekly to see your trend here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Log weight", { rootNav.navigate(Routes.ADD_WEIGHT) }, Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatTile("${s.workouts.size}", "workouts")
            StatTile("${s.totalMinutes}", "minutes")
            StatTile("${s.totalKcal}", "kcal", valueColor = WaterColor)
        }

        Spacer(Modifier.height(16.dp))
        SectionTitle("Recent workouts")
        Spacer(Modifier.height(8.dp))
        if (s.workouts.isEmpty()) {
            Text("No workouts yet - your first one is waiting on the Move tab.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        s.workouts.forEach { w ->
            BloomCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(w.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(LocalDate.ofEpochDay(w.epochDay).format(fmt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${w.minutes} min • ${w.kcal} kcal", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WeightChart(entries: List<WeightEntry>, modifier: Modifier) {
    val weights = entries.map { it.weightKg }
    val minW = ((weights.minOrNull() ?: 0.0) - 1.0)
    val maxW = ((weights.maxOrNull() ?: 1.0) + 1.0)
    val range = (maxW - minW).coerceAtLeast(1.0)
    val line = Rose
    val track = MaterialTheme.colorScheme.surfaceVariant
    Canvas(modifier) {
        val n = entries.size
        if (n < 2) return@Canvas
        val stepX = size.width / (n - 1)
        fun pt(i: Int): Offset {
            val x = stepX * i
            val y = size.height - ((weights[i] - minW) / range).toFloat() * size.height
            return Offset(x, y)
        }
        // baseline
        drawLine(track, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 2f)
        val path = Path().apply {
            moveTo(pt(0).x, pt(0).y)
            for (i in 1 until n) lineTo(pt(i).x, pt(i).y)
        }
        drawPath(path, line, style = Stroke(width = 6f, cap = StrokeCap.Round))
        for (i in 0 until n) drawCircle(line, radius = 7f, center = pt(i))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWeightScreen(onBack: () -> Unit) {
    val vm: ProgressViewModel = viewModel()
    var weight by remember { mutableFloatStateOf(70f) }
    LaunchedEffect(Unit) { weight = vm.currentWeightGuess().toFloat() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log weight") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            Text("%.1f kg".format(weight), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))
            Slider(value = weight, onValueChange = { weight = it }, valueRange = 35f..150f, steps = 229)
            Spacer(Modifier.height(32.dp))
            PrimaryButton("Save", { vm.addWeight(weight.toDouble().let { Math.round(it * 10) / 10.0 }, onBack) }, Modifier.fillMaxWidth())
        }
    }
}
