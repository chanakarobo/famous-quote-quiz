package com.flatrock.famousquotequiz.domain.usecase.quiz

import com.flatrock.famousquotequiz.domain.model.QuizSession
import com.flatrock.famousquotequiz.domain.repository.QuizSessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveQuizSessionUseCase @Inject constructor(
    private val sessionRepository: QuizSessionRepository,
) {
    operator fun invoke(): Flow<QuizSession?> = sessionRepository.observeSession()
}
