package com.flatrock.famousquotequiz.ui.settings

import androidx.lifecycle.viewModelScope
import com.flatrock.famousquotequiz.domain.usecase.settings.ChangeQuizModeUseCase
import com.flatrock.famousquotequiz.domain.usecase.settings.ObserveQuizModeUseCase
import com.flatrock.famousquotequiz.ui.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeQuizMode: ObserveQuizModeUseCase,
    private val changeQuizMode: ChangeQuizModeUseCase,
) : MviViewModel<SettingsState, SettingsIntent, SettingsEffect>(SettingsState()) {

    init {
        observeQuizMode()
            .onEach { mode -> setState { copy(mode = mode) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.ModeChanged -> viewModelScope.launch { changeQuizMode(intent.mode) }
        }
    }
}
