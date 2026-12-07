package com.flatrock.famousquotequiz.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.domain.model.PlayerStats
import com.flatrock.famousquotequiz.domain.model.QuizSession
import com.flatrock.famousquotequiz.domain.model.User
import com.flatrock.famousquotequiz.ui.theme.FamousQuoteQuizTheme

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfileContent(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

@Composable
private fun ProfileContent(
    state: ProfileState,
    onIntent: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        when (val profile = state.profile) {
            ProfileLoad.Loading -> CircularProgressIndicator()
            is ProfileLoad.Failed -> {
                Text(text = stringResource(profile.messageRes), textAlign = TextAlign.Center)
                Button(onClick = { onIntent(ProfileIntent.Retry) }) { Text(text = stringResource(R.string.profile_retry)) }
            }

            is ProfileLoad.Loaded -> InfoCard {
                InfoRow(R.string.profile_name, "${profile.user.firstName} ${profile.user.lastName}")
                InfoRow(R.string.profile_username, profile.user.username)
                InfoRow(R.string.profile_email, profile.user.email)
            }
        }

        InfoCard {
            InfoRow(R.string.profile_sessions_played, state.stats.sessionsPlayed.toString())
            InfoRow(
                R.string.profile_best_score,
                stringResource(
                    R.string.profile_best_score_value,
                    state.stats.bestScore,
                    QuizSession.QUESTIONS_PER_SESSION
                ),
            )
        }

        OutlinedButton(
            onClick = { onIntent(ProfileIntent.LogoutClicked) },
            enabled = !state.isLoggingOut,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
        ) { Text(stringResource(R.string.profile_logout)) }
    }

    if (state.showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { onIntent(ProfileIntent.LogoutCancelled) },
            title = { Text(stringResource(R.string.profile_logout_confirm_title)) },
            text = { Text(stringResource(R.string.profile_logout_confirm_message)) },
            confirmButton = {
                TextButton(onClick = { onIntent(ProfileIntent.LogoutConfirmed) }) {
                    Text(stringResource(R.string.profile_logout_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(ProfileIntent.LogoutCancelled) }) {
                    Text(stringResource(R.string.profile_logout_cancel))
                }
            },
        )
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
    ) {
        Column(
            modifier =
                Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) { content() }
    }
}

@Composable
private fun InfoRow(labelRes: Int, value: String) {
    Column {
        Text(stringResource(labelRes), style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

private val previewUser = User(1, "candidate", "candidate@flatrock.com", "Chanaka", "Perera")

@Preview(showBackground = true)
@Composable
private fun ProfileLoadedPreview() {
    FamousQuoteQuizTheme {
        ProfileContent(
            ProfileState(ProfileLoad.Loaded(previewUser), PlayerStats(sessionsPlayed = 5, bestScore = 8)),
            onIntent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileFailedPreview() {
    FamousQuoteQuizTheme {
        ProfileContent(
            ProfileState(
                ProfileLoad.Failed(R.string.profile_error_no_connection),
                PlayerStats(sessionsPlayed = 5, bestScore = 8)
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileLogoutDialogPreview() {
    FamousQuoteQuizTheme {
        ProfileContent(
            ProfileState(
                ProfileLoad.Loaded(previewUser),
                PlayerStats(sessionsPlayed = 5, bestScore = 8),
                showLogoutConfirmation = true
            ),
            onIntent = {},
        )
    }
}
