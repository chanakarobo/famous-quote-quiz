package com.flatrock.famousquotequiz.domain.usecase.quiz

import com.flatrock.famousquotequiz.domain.model.Answer
import com.flatrock.famousquotequiz.domain.model.QuizSession
import com.flatrock.famousquotequiz.domain.repository.QuizSessionRepository
import javax.inject.Inject

class SubmitAnswerUseCase @Inject constructor(
    private val sessionRepository: QuizSessionRepository,
) {
    suspend operator fun invoke(answer: Answer): QuizSession? =
        sessionRepository.updateSession { session -> session.answer(answer) }
}
