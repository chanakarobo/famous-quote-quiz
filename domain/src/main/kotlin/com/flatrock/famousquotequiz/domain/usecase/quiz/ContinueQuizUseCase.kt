package com.flatrock.famousquotequiz.domain.usecase.quiz

import com.flatrock.famousquotequiz.domain.event.AppEvent
import com.flatrock.famousquotequiz.domain.event.AppEventBus
import com.flatrock.famousquotequiz.domain.model.QuizSession
import com.flatrock.famousquotequiz.domain.repository.QuizSessionRepository
import com.flatrock.famousquotequiz.domain.repository.StatsRepository
import javax.inject.Inject

class ContinueQuizUseCase @Inject constructor(
    private val sessionRepository: QuizSessionRepository,
    private val statsRepository: StatsRepository,
    private val eventBus: AppEventBus,
) {
    suspend operator fun invoke(): QuizSession? {
        var justCompleted: QuizSession? = null
        val updated = sessionRepository.updateSession { session ->
            val next = session.proceed()
            // repeated ok taps can never record the same session twice
            if (!session.isFinished && next.isFinished) justCompleted = next
           return@updateSession next
        }
        justCompleted?.let { completed ->
            statsRepository.recordCompletedSession(completed.score)
            eventBus.publish(AppEvent.QuizCompleted(completed.score, completed.totalQuestions))
        }
        return updated
    }
}
