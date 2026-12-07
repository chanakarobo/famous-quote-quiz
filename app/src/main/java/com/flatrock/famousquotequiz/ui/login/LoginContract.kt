package com.flatrock.famousquotequiz.ui.login

import androidx.annotation.StringRes
import com.flatrock.famousquotequiz.ui.mvi.UiEffect
import com.flatrock.famousquotequiz.ui.mvi.UiIntent
import com.flatrock.famousquotequiz.ui.mvi.UiState

data class LoginState(
    val username: String = "",
    val password: String = "",
    @param:StringRes val usernameError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    @param:StringRes val loginError: Int? = null,
    val isLoading: Boolean = false,
) : UiState

sealed interface LoginIntent : UiIntent {
    data class UsernameChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object Submit : LoginIntent
}

sealed interface LoginEffect : UiEffect {
    data object NavigateToMain : LoginEffect
}
