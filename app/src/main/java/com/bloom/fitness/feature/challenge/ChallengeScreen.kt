package com.bloom.fitness.feature.challenge

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bloom.fitness.BloomViewModel
import com.bloom.fitness.data.content.ChallengeDay
import com.bloom.fitness.ui.components.GradientCard
import com.bloom.fitness.ui.components.PrimaryButton
import com.bloom.fitness.ui.theme.BloomGradients
import com.bloom.fitness.ui.theme.SuccessGreen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class ChallengeViewModel(app: Application) : BloomViewModel(app) {
    val days: List<ChallengeDay> = repo.content.challenge.days
    val name: String = repo.content.challenge.name
    val completed = repo.completedChallengeDays.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val nextDay = repo.nextChallengeDay.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)
    fun programName(id: String): String = repo.content.program(id)?.name ?: id
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(onBack: () -> Unit, onStartDay: (String, Int) -> Unit) {
    val vm: ChallengeViewModel = viewModel()
    val completed by vm.completed.collectAsStateWithLifecycle()
    val nextDay by vm.nextDay.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vm.name) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            val todayDay = vm.days.firstOrNull { it.day == nextDay }
            GradientCard(BloomGradients.hero) {
                if (todayDay == null || nextDay > 30) {
                    Text("Challenge complete! 🎉", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Text("Up next — Day $nextDay", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    Text(todayDay.title, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(vm.programName(todayDay.programId), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton("Start Day $nextDay", { onStartDay(todayDay.programId, todayDay.day) })
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("${completed.size} of 30 days done", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(columns = GridCells.Fixed(5), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(vm.days) { day ->
                    val isDone = completed.contains(day.day)
                    val isToday = day.day == nextDay
                    DayCell(day, isDone, isToday) { onStartDay(day.programId, day.day) }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DayCell(day: ChallengeDay, done: Boolean, today: Boolean, onClick: () -> Unit) {
    val bg = when {
        done -> SuccessGreen
        today -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = if (done || today) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(bg)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (done) "✓" else "${day.day}",
                style = MaterialTheme.typography.titleMedium,
                color = fg,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            if (day.kind == "stretch") Text("stretch", style = MaterialTheme.typography.labelMedium, color = fg)
        }
    }
}
