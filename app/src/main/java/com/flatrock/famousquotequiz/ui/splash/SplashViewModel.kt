package com.flatrock.famousquotequiz.ui.splash

import androidx.lifecycle.viewModelScope
import com.flatrock.famousquotequiz.domain.usecase.auth.CheckSessionUseCase
import com.flatrock.famousquotequiz.ui.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    checkSession: CheckSessionUseCase,
) : MviViewModel<SplashState, SplashIntent, SplashEffect>(SplashState) {

    init {
        viewModelScope.launch {
            sendEffect(
                if (checkSession()) SplashEffect.NavigateToMain else SplashEffect.NavigateToLogin
            )
        }
    }

    override fun onIntent(intent: SplashIntent) = Unit
}
