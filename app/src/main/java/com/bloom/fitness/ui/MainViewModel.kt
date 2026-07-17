package com.bloom.fitness.ui

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.bloom.fitness.BloomViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class MainGate { Loading, Onboard, Home }

class MainViewModel(app: Application) : BloomViewModel(app) {
    val state = repo.profile
        .map { if (it.onboarded) MainGate.Home else MainGate.Onboard }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MainGate.Loading)
}
