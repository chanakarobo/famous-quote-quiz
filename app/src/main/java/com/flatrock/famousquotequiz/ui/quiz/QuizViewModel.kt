package com.flatrock.famousquotequiz.ui.quiz

import androidx.lifecycle.viewModelScope
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.error.DomainError
import com.flatrock.famousquotequiz.domain.model.QuizSession
import com.flatrock.famousquotequiz.domain.usecase.auth.ObserveLoggedInUseCase
import com.flatrock.famousquotequiz.domain.usecase.quiz.ContinueQuizUseCase
import com.flatrock.famousquotequiz.domain.usecase.quiz.ObserveQuizSessionUseCase
import com.flatrock.famousquotequiz.domain.usecase.quiz.StartNewQuizUseCase
import com.flatrock.famousquotequiz.domain.usecase.quiz.SubmitAnswerUseCase
import com.flatrock.famousquotequiz.domain.usecase.quotes.EnsureQuotesAvailableUseCase
import com.flatrock.famousquotequiz.ui.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    observeQuizSession: ObserveQuizSessionUseCase,
    observeLoggedIn: ObserveLoggedInUseCase,
    private val ensureQuotesAvailable: EnsureQuotesAvailableUseCase,
    private val startNewQuiz: StartNewQuizUseCase,
    private val submitAnswer: SubmitAnswerUseCase,
    private val continueQuiz: ContinueQuizUseCase,
) : MviViewModel<QuizState, QuizIntent, QuizEffect>(QuizState.Loading) {

    private var prepareJob: Job? = null

    init {
        combine(observeQuizSession(), observeLoggedIn()) { session, loggedIn -> session to loggedIn }
            .onEach { (session, loggedIn) ->
                when {
                    session != null -> setState { session.toUiState() }
                    loggedIn -> prepareQuiz()
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: QuizIntent) {
        when (intent) {
            is QuizIntent.Answer -> viewModelScope.launch { submitAnswer(intent.answer) }
            QuizIntent.DialogConfirmed -> viewModelScope.launch { continueQuiz() }
            QuizIntent.StartAgain, QuizIntent.Retry -> prepareQuiz()
        }
    }

    private fun prepareQuiz() {
        if (prepareJob?.isActive == true) return
        prepareJob = viewModelScope.launch {
            setState { QuizState.Loading }
            when (val result = ensureQuotesAvailable()) {
                is DataResult.Success -> startNewQuiz()
                is DataResult.Failure -> setState { QuizState.Error(result.error.toMessage()) }
            }
        }
    }

    private fun QuizSession.toUiState(): QuizState =
        if (isFinished) {
            QuizState.Finished(score = score, totalQuestions = totalQuestions)
        } else {
            QuizState.Playing(
                questionNumber = questionNumber,
                totalQuestions = totalQuestions,
                score = score,
                question = checkNotNull(currentQuestion),
                result = pendingResult,
            )
        }

    private fun DomainError.toMessage(): Int = when (this) {
        DomainError.NoConnection -> R.string.quiz_error_no_connection
        DomainError.InvalidCredentials, DomainError.SessionExpired, DomainError.Server -> R.string.quiz_error_server
    }
}
