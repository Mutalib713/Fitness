package com.bloom.fitness.feature.player

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.bloom.fitness.BloomViewModel
import com.bloom.fitness.coach.VoiceCoach
import com.bloom.fitness.data.content.Exercise
import com.bloom.fitness.domain.CalorieEstimator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlayerPhase(
    val isRest: Boolean,
    val title: String,
    val subtitle: String,
    val animKey: String,
    val seconds: Int,
    val reps: Int?,
    val instructions: List<String>,
    val tip: String
)

data class PlayerState(
    val loading: Boolean = true,
    val finished: Boolean = false,
    val index: Int = 0,
    val total: Int = 0,
    val phase: PlayerPhase? = null,
    val secondsLeft: Int = 0,
    val playing: Boolean = true,
    val voiceOn: Boolean = true,
    val programName: String = "",
    val summaryMinutes: Int = 0,
    val summaryKcal: Int = 0
)

class PlayerViewModel(app: Application, savedState: SavedStateHandle) : BloomViewModel(app) {

    private val programId: String = savedState.get<String>("programId").orEmpty()
    private val challengeDay: Int = savedState.get<Int>("day") ?: 0

    private val voice = VoiceCoach(app)
    private val phases = mutableListOf<PlayerPhase>()
    private var totalSeconds = 0
    private var weightKg = 70.0
    private var timerJob: Job? = null

    private val _state = MutableStateFlow(PlayerState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val program = repo.content.program(programId)
            val settings = repo.settings.first()
            val profile = repo.profile.first()
            weightKg = repo.latestWeight().first()?.weightKg ?: profile.weightKg
            voice.enabled = settings.voiceEnabled

            program?.steps?.forEach { step ->
                val ex: Exercise? = repo.content.exercise(step.exerciseId)
                val isReps = ex?.mode == "reps"
                val workSeconds = if (isReps) (step.value * 3).coerceAtLeast(10) else step.value
                phases += PlayerPhase(
                    isRest = false,
                    title = ex?.name ?: step.exerciseId,
                    subtitle = ex?.muscles?.joinToString(", ") ?: "",
                    animKey = ex?.anim ?: "idle",
                    seconds = workSeconds,
                    reps = if (isReps) step.value else null,
                    instructions = ex?.instructions ?: emptyList(),
                    tip = ex?.tip ?: ""
                )
                if (step.restSec > 0) {
                    phases += PlayerPhase(
                        isRest = true,
                        title = "Rest",
                        subtitle = "Breathe. Get ready.",
                        animKey = "idle",
                        seconds = step.restSec,
                        reps = null,
                        instructions = emptyList(),
                        tip = ""
                    )
                }
            }
            totalSeconds = phases.sumOf { it.seconds }

            if (phases.isEmpty()) {
                _state.value = PlayerState(loading = false, finished = true, programName = program?.name ?: "")
            } else {
                _state.value = PlayerState(
                    loading = false,
                    index = 0,
                    total = phases.size,
                    phase = phases[0],
                    secondsLeft = phases[0].seconds,
                    voiceOn = settings.voiceEnabled,
                    programName = program?.name ?: ""
                )
                announce(phases[0])
                runTimer()
            }
        }
    }

    private fun announce(phase: PlayerPhase) {
        if (phase.isRest) {
            voice.say("Rest.", flush = true)
        } else {
            val what = phase.reps?.let { "$it ${phase.title}" } ?: phase.title
            voice.say(what, flush = true)
        }
    }

    private fun runTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val cur = _state.value
                if (cur.finished || !cur.playing || cur.phase == null) continue
                val left = cur.secondsLeft - 1
                if (left <= 3 && left > 0 && !cur.phase.isRest) voice.say(left.toString())
                if (left <= 0) advance() else _state.value = cur.copy(secondsLeft = left)
            }
        }
    }

    private fun advance() {
        val cur = _state.value
        val nextIndex = cur.index + 1
        if (nextIndex >= phases.size) {
            finish()
        } else {
            val next = phases[nextIndex]
            _state.value = cur.copy(index = nextIndex, phase = next, secondsLeft = next.seconds)
            announce(next)
        }
    }

    fun togglePlay() {
        val cur = _state.value
        _state.value = cur.copy(playing = !cur.playing)
        if (cur.playing) voice.stop()
    }

    fun skip() {
        voice.stop()
        advance()
    }

    fun previous() {
        val cur = _state.value
        val prevIndex = (cur.index - 1).coerceAtLeast(0)
        val prev = phases[prevIndex]
        _state.value = cur.copy(index = prevIndex, phase = prev, secondsLeft = prev.seconds, finished = false)
        announce(prev)
    }

    fun toggleVoice() {
        val cur = _state.value
        val on = !cur.voiceOn
        voice.enabled = on
        if (!on) voice.stop()
        _state.value = cur.copy(voiceOn = on)
        viewModelScope.launch {
            val s = repo.settings.first()
            repo.updateSettings(s.copy(voiceEnabled = on))
        }
    }

    private fun finish() {
        timerJob?.cancel()
        val minutes = (totalSeconds / 60.0).roundToIntSafe()
        val program = repo.content.program(programId)
        val intensity = when (program?.intensity) {
            "VIGOROUS" -> CalorieEstimator.Intensity.VIGOROUS
            "GENTLE" -> CalorieEstimator.Intensity.GENTLE
            else -> CalorieEstimator.Intensity.MODERATE
        }
        val kcal = CalorieEstimator.kcal(weightKg, intensity, minutes)
        voice.say("Well done! You did it.", flush = true)
        viewModelScope.launch {
            repo.logWorkout(
                programId = programId,
                name = program?.name ?: "Workout",
                minutes = minutes,
                kcal = kcal,
                challengeDay = challengeDay
            )
        }
        _state.value = _state.value.copy(finished = true, summaryMinutes = minutes, summaryKcal = kcal)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        voice.shutdown()
    }
}

private fun Double.roundToIntSafe(): Int = Math.max(1, Math.round(this).toInt())
