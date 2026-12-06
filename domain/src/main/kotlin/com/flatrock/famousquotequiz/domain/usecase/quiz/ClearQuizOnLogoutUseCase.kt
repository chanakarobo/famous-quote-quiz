package com.flatrock.famousquotequiz.domain.usecase.quiz

import com.flatrock.famousquotequiz.domain.event.AppEvent
import com.flatrock.famousquotequiz.domain.event.AppEventBus
import com.flatrock.famousquotequiz.domain.repository.QuizSessionRepository
import kotlinx.coroutines.flow.filterIsInstance
import javax.inject.Inject

class ClearQuizOnLogoutUseCase @Inject constructor(
    private val eventBus: AppEventBus,
    private val sessionRepository: QuizSessionRepository,
) {
    suspend operator fun invoke() {
        eventBus.events
            .filterIsInstance<AppEvent.LoggedOut>()
            .collect { sessionRepository.clearSession() }
    }
}
