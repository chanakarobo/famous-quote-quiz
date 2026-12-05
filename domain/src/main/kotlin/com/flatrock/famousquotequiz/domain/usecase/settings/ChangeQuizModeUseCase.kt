package com.flatrock.famousquotequiz.domain.usecase.settings

import com.flatrock.famousquotequiz.domain.event.AppEvent
import com.flatrock.famousquotequiz.domain.event.AppEventBus
import com.flatrock.famousquotequiz.domain.model.QuizMode
import com.flatrock.famousquotequiz.domain.repository.QuizSessionRepository
import com.flatrock.famousquotequiz.domain.repository.SettingsRepository
import javax.inject.Inject


// saves the new mode and discards the quiz in progress then publishes QuizRestarted
class ChangeQuizModeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val sessionRepository: QuizSessionRepository,
    private val eventBus: AppEventBus,
) {
    suspend operator fun invoke(mode: QuizMode) {
        if (settingsRepository.getQuizMode() == mode) return
        settingsRepository.setQuizMode(mode)
        sessionRepository.clearSession()
        eventBus.publish(AppEvent.QuizRestarted)
    }
}
