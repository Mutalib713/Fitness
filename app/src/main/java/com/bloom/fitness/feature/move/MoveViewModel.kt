package com.bloom.fitness.feature.move

import android.app.Application
import com.bloom.fitness.BloomViewModel
import com.bloom.fitness.data.content.Exercise
import com.bloom.fitness.data.content.Program
import com.bloom.fitness.data.content.ProgramStep
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope

class MoveViewModel(app: Application) : BloomViewModel(app) {

    /** Featured programs shown on the Move tab (utility routines are excluded). */
    val programs: List<Program> = repo.content.programs
        .filter { it.id != "warmup" && it.id != "stretch" }

    val warmupAndStretch: List<Program> = repo.content.programs
        .filter { it.id == "warmup" || it.id == "stretch" }

    val nextChallengeDay = repo.nextChallengeDay
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    fun program(id: String): Program? = repo.content.program(id)
    fun minutes(p: Program): Int = repo.content.programMinutes(p)
    fun exercise(id: String): Exercise? = repo.content.exercise(id)

    fun steps(p: Program): List<Pair<ProgramStep, Exercise?>> =
        p.steps.map { it to repo.content.exercise(it.exerciseId) }
}
