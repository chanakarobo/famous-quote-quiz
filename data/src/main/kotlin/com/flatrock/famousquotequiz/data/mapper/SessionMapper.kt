package com.flatrock.famousquotequiz.data.mapper

import com.flatrock.famousquotequiz.data.local.session.StoredQuestion
import com.flatrock.famousquotequiz.data.local.session.StoredQuote
import com.flatrock.famousquotequiz.data.local.session.StoredResult
import com.flatrock.famousquotequiz.data.local.session.StoredSession
import com.flatrock.famousquotequiz.domain.model.AnswerResult
import com.flatrock.famousquotequiz.domain.model.Question
import com.flatrock.famousquotequiz.domain.model.QuizMode
import com.flatrock.famousquotequiz.domain.model.QuizSession
import com.flatrock.famousquotequiz.domain.model.Quote

internal fun QuizSession.toStored(): StoredSession = StoredSession(
    mode = mode.name,
    questions = questions.map { it.toStored() },
    currentIndex = currentIndex,
    score = score,
    pendingResult = pendingResult?.let { StoredResult(it.isCorrect, it.correctAuthor) },
)

internal fun StoredSession.toDomain(): QuizSession = QuizSession(
    mode = QuizMode.valueOf(mode),
    questions = questions.map { it.toDomain() },
    currentIndex = currentIndex,
    score = score,
    pendingResult = pendingResult?.let { AnswerResult(it.isCorrect, it.correctAuthor) },
)

private fun Question.toStored(): StoredQuestion = when (this) {
    is Question.Binary -> StoredQuestion.Binary(quote.toStored(), suggestedAuthor)
    is Question.MultipleChoice -> StoredQuestion.MultipleChoice(quote.toStored(), options)
}

private fun StoredQuestion.toDomain(): Question = when (this) {
    is StoredQuestion.Binary -> Question.Binary(quote.toDomain(), suggestedAuthor)
    is StoredQuestion.MultipleChoice -> Question.MultipleChoice(quote.toDomain(), options)
}

private fun Quote.toStored(): StoredQuote = StoredQuote(id, text, author)

private fun StoredQuote.toDomain(): Quote = Quote(id, text, author)
