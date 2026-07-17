package com.bloom.fitness.feature.profile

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bloom.fitness.domain.ActivityLevel
import com.bloom.fitness.domain.Goal
import com.bloom.fitness.ui.components.BloomCard
import com.bloom.fitness.ui.components.GradientCard
import com.bloom.fitness.ui.components.SectionTitle
import com.bloom.fitness.ui.theme.BloomGradients

@Composable
fun ProfileTab() {
    val vm: ProfileViewModel = viewModel()
    val s by vm.state.collectAsStateWithLifecycle()
    val p = s.profile

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(if (p.name.isNotBlank()) p.name else "Your profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        s.targets?.let { t ->
            GradientCard(BloomGradients.hero) {
                Text("Your daily targets", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("${t.calorieTarget} kcal • ${t.proteinG}g protein", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text("${t.waterGlasses} glasses water • BMR ${t.bmr}", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
        }

        Spacer(Modifier.height(16.dp))
        BloomCard {
            SectionTitle("Weight")
            Text("%.0f kg".format(p.weightKg), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Slider(
                value = p.weightKg.toFloat(),
                onValueChange = { vm.saveProfile(p.copy(weightKg = it.toDouble())) },
                valueRange = 40f..130f
            )
        }

        Spacer(Modifier.height(16.dp))
        BloomCard {
            SectionTitle("Goal")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Goal.entries.forEach { g ->
                    val sel = p.goal == g.name
                    FilterChip(
                        selected = sel,
                        onClick = { vm.saveProfile(p.copy(goal = g.name)) },
                        label = { Text(g.label) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        BloomCard {
            SectionTitle("Activity level")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ActivityLevel.entries.forEach { a ->
                    val sel = p.activity == a.name
                    FilterChip(
                        selected = sel,
                        onClick = { vm.saveProfile(p.copy(activity = a.name)) },
                        label = { Text(a.label) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        BloomCard {
            SectionTitle("Reminders")
            Spacer(Modifier.height(8.dp))
            SettingSwitch("Daily workout reminder", s.settings.workoutReminderEnabled) {
                vm.saveSettings(s.settings.copy(workoutReminderEnabled = it))
            }
            Text("Time: %02d:00".format(s.settings.workoutHour), style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = s.settings.workoutHour.toFloat(),
                onValueChange = { vm.saveSettings(s.settings.copy(workoutHour = it.toInt())) },
                valueRange = 5f..21f
            )
            SettingSwitch("Water reminders (every few hours)", s.settings.waterReminderEnabled) {
                vm.saveSettings(s.settings.copy(waterReminderEnabled = it))
            }
            SettingSwitch("Voice coach", s.settings.voiceEnabled) {
                vm.saveSettings(s.settings.copy(voiceEnabled = it))
            }
        }

        Spacer(Modifier.height(16.dp))
        BloomCard {
            SectionTitle("About Bloom")
            Spacer(Modifier.height(6.dp))
            Text(
                "Bloom works 100% offline and keeps all your data on this phone only. It offers general wellness guidance, not medical advice. If you are pregnant or have a health condition, please check with a doctor before starting.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text("Made with love, just for you. 🌸", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
