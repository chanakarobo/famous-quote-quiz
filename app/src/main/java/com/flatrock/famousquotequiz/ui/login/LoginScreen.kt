package com.flatrock.famousquotequiz.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.ui.mvi.CollectEffects
import androidx.compose.ui.tooling.preview.Preview
import com.flatrock.famousquotequiz.ui.theme.ErrorRed
import com.flatrock.famousquotequiz.ui.theme.FamousQuoteQuizTheme

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            LoginEffect.NavigateToMain -> onLoggedIn()
        }
    }

    LoginContent(state = state, onIntent = viewModel::onIntent)
}

@Composable
private fun LoginContent(state: LoginState, onIntent: (LoginIntent) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier.widthIn(max = 400.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineMedium)

                OutlinedTextField(
                    value = state.username,
                    onValueChange = { onIntent(LoginIntent.UsernameChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.login_username_label)) },
                    placeholder = { Text(stringResource(R.string.login_username_hint)) },
                    isError = state.usernameError != null,
                    supportingText = state.usernameError?.let { { ErrorLabel(it) } },
                    singleLine = true,
                    enabled = !state.isLoading,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )

                OutlinedTextField(
                    value = state.password,
                    onValueChange = { onIntent(LoginIntent.PasswordChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.login_password_label)) },
                    placeholder = { Text(stringResource(R.string.login_password_hint)) },
                    isError = state.passwordError != null,
                    supportingText = state.passwordError?.let { { ErrorLabel(it) } },
                    singleLine = true,
                    enabled = !state.isLoading,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onIntent(LoginIntent.Submit) }),
                )

                state.loginError?.let { ErrorLabel(it) }

                Button(
                    onClick = { onIntent(LoginIntent.Submit) },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.login_button))
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorLabel(messageRes: Int) {
    Text(stringResource(messageRes), color = ErrorRed, style = MaterialTheme.typography.bodySmall)
}

@Preview(showBackground = true)
@Composable
private fun LoginEmptyPreview() {
    FamousQuoteQuizTheme { LoginContent(state = LoginState(), onIntent = {}) }
}

@Preview(showBackground = true)
@Composable
private fun LoginFieldErrorsPreview() {
    FamousQuoteQuizTheme {
        LoginContent(
            state = LoginState(
                usernameError = R.string.login_error_username_required,
                passwordError = R.string.login_error_password_required,
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginFailedPreview() {
    FamousQuoteQuizTheme {
        LoginContent(
            state = LoginState(
                username = "candidate",
                password = "wrong",
                loginError = R.string.login_error_invalid_credentials,
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginLoadingPreview() {
    FamousQuoteQuizTheme {
        LoginContent(state = LoginState(username = "candidate", password = "quiz2026", isLoading = true), onIntent = {})
    }
}
