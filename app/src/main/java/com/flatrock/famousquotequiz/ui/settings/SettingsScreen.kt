package com.flatrock.famousquotequiz.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.domain.model.QuizMode
import com.flatrock.famousquotequiz.ui.theme.FamousQuoteQuizTheme

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsContent(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

@Composable
private fun SettingsContent(state: SettingsState, onIntent: (SettingsIntent) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        )

        Row(
            Modifier.widthIn(max = 480.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.settings_multiple_choice_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.settings_multiple_choice_description),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Switch(
                checked = state.mode == QuizMode.MULTIPLE_CHOICE,
                onCheckedChange = { checked ->
                    onIntent(
                        SettingsIntent.ModeChanged(if (checked) QuizMode.MULTIPLE_CHOICE else QuizMode.BINARY)
                    )
                },
                enabled = state.mode != null,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsBinaryPreview() {
    FamousQuoteQuizTheme { SettingsContent(SettingsState(QuizMode.BINARY), onIntent = {}) }
}

@Preview(showBackground = true)
@Composable
private fun SettingsMultipleChoicePreview() {
    FamousQuoteQuizTheme { SettingsContent(SettingsState(QuizMode.MULTIPLE_CHOICE), onIntent = {}) }
}
