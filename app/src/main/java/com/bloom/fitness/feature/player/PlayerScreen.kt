package com.bloom.fitness.feature.player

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bloom.fitness.coach.CoachAnimation
import com.bloom.fitness.ui.components.BloomCard
import com.bloom.fitness.ui.components.PrimaryButton
import com.bloom.fitness.ui.components.ProgressRing
import com.bloom.fitness.ui.theme.BloomGradients
import com.bloom.fitness.ui.theme.SuccessGreen

@Composable
fun PlayerScreen(onFinish: () -> Unit) {
    val vm: PlayerViewModel = viewModel()
    val s by vm.state.collectAsStateWithLifecycle()

    if (s.finished) {
        CompletionView(minutes = s.summaryMinutes, kcal = s.summaryKcal, name = s.programName, onDone = onFinish)
        return
    }

    val phase = s.phase ?: return
    Column(
        Modifier
            .fillMaxSize()
            .background(if (phase.isRest) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onFinish) { Icon(Icons.Filled.Close, "Close") }
            Spacer(Modifier.weight(1f))
            Text("${s.index + 1} / ${s.total}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { vm.toggleVoice() }) {
                Icon(
                    if (s.voiceOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    "Voice"
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            CoachAnimation(
                animKey = phase.animKey,
                modifier = Modifier.fillMaxSize().padding(12.dp),
                playing = s.playing,
                cycleMillis = if (phase.isRest) 2600 else 1200
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(phase.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        if (phase.subtitle.isNotBlank()) {
            Text(phase.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
            ProgressRing(
                progress = if (phase.seconds > 0) 1f - s.secondsLeft.toFloat() / phase.seconds else 0f,
                modifier = Modifier.size(150.dp),
                ringColor = if (phase.isRest) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                center = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${s.secondsLeft}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                        phase.reps?.let { Text("aim: $it reps", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            )
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.previous() }, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Filled.SkipPrevious, "Previous", modifier = Modifier.size(36.dp))
            }
            Box(
                Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = { vm.togglePlay() }, modifier = Modifier.size(76.dp)) {
                    Icon(
                        if (s.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            IconButton(onClick = { vm.skip() }, modifier = Modifier.size(56.dp)) {
                Icon(Icons.Filled.SkipNext, "Skip", modifier = Modifier.size(36.dp))
            }
        }

        Spacer(Modifier.height(16.dp))
        if (phase.instructions.isNotEmpty()) {
            BloomCard {
                Text("How to do it", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                phase.instructions.forEachIndexed { i, step ->
                    Text("${i + 1}. $step", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                }
                if (phase.tip.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("💡 ${phase.tip}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CompletionView(minutes: Int, kcal: Int, name: String, onDone: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BloomGradients.hero)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉", style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(12.dp))
        Text("You did it!", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(name, style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$minutes", style = MaterialTheme.typography.displaySmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text("minutes", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$kcal", style = MaterialTheme.typography.displaySmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text("kcal burned", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
        }
        Spacer(Modifier.height(36.dp))
        PrimaryButton("Finish", onDone, Modifier.fillMaxWidth())
    }
}
