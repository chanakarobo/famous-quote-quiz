package com.flatrock.famousquotequiz.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.flatrock.famousquotequiz.domain.model.Answer
import com.flatrock.famousquotequiz.domain.model.AnswerResult
import com.flatrock.famousquotequiz.domain.model.Question
import com.flatrock.famousquotequiz.domain.model.Quote
import com.flatrock.famousquotequiz.ui.theme.FamousQuoteQuizTheme

@Composable
fun QuizScreen(
    modifier: Modifier = Modifier,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    QuizContent(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

@Composable
private fun QuizContent(state: QuizState, onIntent: (QuizIntent) -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (state) {
            QuizState.Loading -> CircularProgressIndicator()
            is QuizState.Error -> ErrorContent(state, onRetry = { onIntent(QuizIntent.Retry) })
            is QuizState.Playing -> PlayingContent(state, onIntent)
            is QuizState.Finished -> FinishedContent(state, onStartAgain = { onIntent(QuizIntent.StartAgain) })
        }
    }
}

@Composable
private fun ErrorContent(state: QuizState.Error, onRetry: () -> Unit) {
    Column(
        Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(state.messageRes), textAlign = TextAlign.Center)
        Button(onClick = onRetry) { Text(stringResource(R.string.quiz_retry)) }
    }
}

@Composable
private fun PlayingContent(state: QuizState.Playing, onIntent: (QuizIntent) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Row(Modifier.widthIn(max = 480.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.quiz_progress, state.questionNumber, state.totalQuestions))
            Text(stringResource(R.string.quiz_score, state.score))
        }

        Card(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Text(
                text = "“${state.question.quote.text}”",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(20.dp),
            )
        }

        val canAnswer = state.result == null
        when (val question = state.question) {
            is Question.Binary -> BinaryAnswers(question, canAnswer, onIntent)
            is Question.MultipleChoice -> ChoiceAnswers(question, canAnswer, onIntent)
        }
    }

    state.result?.let { result ->
        ResultDialog(result, onConfirm = { onIntent(QuizIntent.DialogConfirmed) })
    }
}

@Composable
private fun BinaryAnswers(question: Question.Binary, enabled: Boolean, onIntent: (QuizIntent) -> Unit) {
    Column(
        Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.quiz_binary_prompt, question.suggestedAuthor),
            style = MaterialTheme.typography.titleMedium,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { onIntent(QuizIntent.Answer(Answer.YesNo(true))) },
                enabled = enabled,
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.quiz_yes)) }
            Button(
                onClick = { onIntent(QuizIntent.Answer(Answer.YesNo(false))) },
                enabled = enabled,
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(R.string.quiz_no)) }
        }
    }
}

@Composable
private fun ChoiceAnswers(question: Question.MultipleChoice, enabled: Boolean, onIntent: (QuizIntent) -> Unit) {
    Column(
        Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.quiz_multiple_choice_prompt), style = MaterialTheme.typography.titleMedium)
        question.options.forEach { author ->
            OutlinedButton(
                onClick = { onIntent(QuizIntent.Answer(Answer.Choice(author))) },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(author) }
        }
    }
}

@Composable
private fun ResultDialog(result: AnswerResult, onConfirm: () -> Unit) {
    val message = if (result.isCorrect) {
        stringResource(R.string.quiz_dialog_correct, result.correctAuthor)
    } else {
        stringResource(R.string.quiz_dialog_wrong, result.correctAuthor)
    }
    AlertDialog(
        onDismissRequest = {},
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.quiz_dialog_ok)) } },
    )
}

@Composable
private fun FinishedContent(state: QuizState.Finished, onStartAgain: () -> Unit) {
    Column(
        Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.quiz_finished_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.quiz_finished_score, state.score, state.totalQuestions),
            style = MaterialTheme.typography.titleLarge,
        )
        Button(onClick = onStartAgain) { Text(stringResource(R.string.quiz_start_again)) }
    }
}

private val previewQuote = Quote(1, "The only thing we have to fear is fear itself.", "Franklin D. Roosevelt")

@Preview(showBackground = true)
@Composable
private fun QuizBinaryPreview() {
    FamousQuoteQuizTheme {
        QuizContent(
            QuizState.Playing(3, 10, 2, Question.Binary(previewQuote, "Winston Churchill"), result = null),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizMultipleChoicePreview() {
    FamousQuoteQuizTheme {
        QuizContent(
            QuizState.Playing(
                4, 10, 3,
                Question.MultipleChoice(previewQuote, listOf("Winston Churchill", "Franklin D. Roosevelt", "Abraham Lincoln")),
                result = null,
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizDialogPreview() {
    FamousQuoteQuizTheme {
        QuizContent(
            QuizState.Playing(
                3, 10, 2, Question.Binary(previewQuote, "Winston Churchill"),
                result = AnswerResult(isCorrect = false, correctAuthor = "Franklin D. Roosevelt"),
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizFinishedPreview() {
    FamousQuoteQuizTheme { QuizContent(QuizState.Finished(7, 10), onIntent = {}) }
}

@Preview(showBackground = true)
@Composable
private fun QuizErrorPreview() {
    FamousQuoteQuizTheme { QuizContent(QuizState.Error(R.string.quiz_error_no_connection), onIntent = {}) }
}

@Preview(showBackground = true)
@Composable
private fun QuizLoadingPreview() {
    FamousQuoteQuizTheme { QuizContent(QuizState.Loading, onIntent = {}) }
}
