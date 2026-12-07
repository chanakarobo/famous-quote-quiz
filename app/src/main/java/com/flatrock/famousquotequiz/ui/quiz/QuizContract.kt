package com.flatrock.famousquotequiz.ui.quiz

import androidx.annotation.StringRes
import com.flatrock.famousquotequiz.domain.model.Answer
import com.flatrock.famousquotequiz.domain.model.AnswerResult
import com.flatrock.famousquotequiz.domain.model.Question
import com.flatrock.famousquotequiz.ui.mvi.UiEffect
import com.flatrock.famousquotequiz.ui.mvi.UiIntent
import com.flatrock.famousquotequiz.ui.mvi.UiState

sealed interface QuizState : UiState {

    data object Loading : QuizState

    data class Error(@param:StringRes val messageRes: Int) : QuizState

    data class Playing(
        val questionNumber: Int,
        val totalQuestions: Int,
        val score: Int,
        val question: Question,
        val result: AnswerResult?,
    ) : QuizState

    data class Finished(val score: Int, val totalQuestions: Int) : QuizState
}

sealed interface QuizIntent : UiIntent {
    data class Answer(val answer: com.flatrock.famousquotequiz.domain.model.Answer) : QuizIntent
    data object DialogConfirmed : QuizIntent
    data object StartAgain : QuizIntent
    data object Retry : QuizIntent
}

sealed interface QuizEffect : UiEffect
