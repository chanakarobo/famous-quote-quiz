package com.flatrock.famousquotequiz.ui.splash

import com.flatrock.famousquotequiz.ui.mvi.UiEffect
import com.flatrock.famousquotequiz.ui.mvi.UiIntent
import com.flatrock.famousquotequiz.ui.mvi.UiState

data object SplashState : UiState

sealed interface SplashIntent : UiIntent

sealed interface SplashEffect : UiEffect {
    data object NavigateToMain : SplashEffect
    data object NavigateToLogin : SplashEffect
}
