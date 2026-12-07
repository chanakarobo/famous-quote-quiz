package com.flatrock.famousquotequiz.ui.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.ui.mvi.CollectEffects
import androidx.compose.ui.tooling.preview.Preview
import com.flatrock.famousquotequiz.ui.theme.FamousQuoteQuizTheme

@Composable
fun SplashScreen(
    onLoggedIn: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            SplashEffect.NavigateToMain -> onLoggedIn()
            SplashEffect.NavigateToLogin -> onLoggedOut()
        }
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    Column(
        modifier =
            Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        CircularProgressIndicator(Modifier.padding(top = 24.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashContentPreview() {
    FamousQuoteQuizTheme { SplashContent() }
}
