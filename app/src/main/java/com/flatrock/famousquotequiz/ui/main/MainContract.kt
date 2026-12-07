package com.flatrock.famousquotequiz.ui.main

import androidx.annotation.StringRes
import com.flatrock.famousquotequiz.ui.mvi.UiEffect
import com.flatrock.famousquotequiz.ui.mvi.UiIntent
import com.flatrock.famousquotequiz.ui.mvi.UiState

data class MainState(
    val showProfileBadge: Boolean = false,
) : UiState

sealed interface MainIntent : UiIntent {
    data object ProfileOpened : MainIntent
}

sealed interface MainEffect : UiEffect {
    data class ShowMessage(@param:StringRes val messageRes: Int) : MainEffect
    data object NavigateToLogin : MainEffect
}
