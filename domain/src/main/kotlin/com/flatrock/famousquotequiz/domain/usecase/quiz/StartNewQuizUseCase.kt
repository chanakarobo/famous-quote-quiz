package com.flatrock.famousquotequiz.domain.usecase.quiz

import com.flatrock.famousquotequiz.domain.model.QuizSession
import com.flatrock.famousquotequiz.domain.quiz.QuestionGenerator
import com.flatrock.famousquotequiz.domain.repository.QuizSessionRepository
import com.flatrock.famousquotequiz.domain.repository.QuoteRepository
import com.flatrock.famousquotequiz.domain.repository.SettingsRepository
import javax.inject.Inject

class StartNewQuizUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
    private val settingsRepository: SettingsRepository,
    private val sessionRepository: QuizSessionRepository,
    private val questionGenerator: QuestionGenerator,
) {
    suspend operator fun invoke(): QuizSession {
        val mode = settingsRepository.getQuizMode()
        val quotes = quoteRepository
            .getRandomQuotes(QuizSession.QUESTIONS_PER_SESSION)
            .distinctBy { it.id }
        val authors = quoteRepository.getAuthors()

        val session = QuizSession(
            mode = mode,
            questions = questionGenerator.generate(quotes, authors, mode),
        )
        sessionRepository.saveSession(session)
        return session
    }
}
