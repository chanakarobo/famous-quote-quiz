package com.flatrock.famousquotequiz.ui.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.domain.error.DomainError
import com.flatrock.famousquotequiz.domain.usecase.auth.LoginResult
import com.flatrock.famousquotequiz.domain.usecase.auth.LoginUseCase
import com.flatrock.famousquotequiz.ui.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val login: LoginUseCase,
    // survives process death so typed text is restored
    private val savedStateHandle: SavedStateHandle,
) : MviViewModel<LoginState, LoginIntent, LoginEffect>(
    LoginState(
        username = savedStateHandle[KEY_USERNAME] ?: "",
        password = savedStateHandle[KEY_PASSWORD] ?: "",
    )
) {

    override fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.UsernameChanged -> {
                savedStateHandle[KEY_USERNAME] = intent.value
                setState { copy(username = intent.value, usernameError = null, loginError = null) }
            }
            is LoginIntent.PasswordChanged -> {
                savedStateHandle[KEY_PASSWORD] = intent.value
                setState { copy(password = intent.value, passwordError = null, loginError = null) }
            }
            LoginIntent.Submit -> submit()
        }
    }

    private fun submit() {
        if (state.value.isLoading) return
        setState { copy(isLoading = true, usernameError = null, passwordError = null, loginError = null) }

        val current = state.value
        viewModelScope.launch {
            when (val result = login(current.username, current.password)) {
                is LoginResult.Success -> sendEffect(LoginEffect.NavigateToMain)
                is LoginResult.InvalidInput -> setState {
                    copy(
                        isLoading = false,
                        usernameError = if (result.usernameMissing) R.string.login_error_username_required else null,
                        passwordError = if (result.passwordMissing) R.string.login_error_password_required else null,
                    )
                }
                is LoginResult.Failure -> setState {
                    copy(isLoading = false, loginError = result.error.toMessage())
                }
            }
        }
    }

    private fun DomainError.toMessage(): Int = when (this) {
        DomainError.InvalidCredentials -> R.string.login_error_invalid_credentials
        DomainError.NoConnection -> R.string.login_error_no_connection
        DomainError.Server, DomainError.SessionExpired -> R.string.login_error_server
    }

    private companion object {
        const val KEY_USERNAME = "username"
        const val KEY_PASSWORD = "password"
    }
}
