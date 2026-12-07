package com.flatrock.famousquotequiz.ui.settings

import com.flatrock.famousquotequiz.domain.model.QuizMode
import com.flatrock.famousquotequiz.ui.mvi.UiEffect
import com.flatrock.famousquotequiz.ui.mvi.UiIntent
import com.flatrock.famousquotequiz.ui.mvi.UiState

data class SettingsState(
    val mode: QuizMode? = null,
) : UiState

sealed interface SettingsIntent : UiIntent {
    data class ModeChanged(val mode: QuizMode) : SettingsIntent
}

sealed interface SettingsEffect : UiEffect
