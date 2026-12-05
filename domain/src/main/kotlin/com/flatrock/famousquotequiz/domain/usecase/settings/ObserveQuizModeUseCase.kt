package com.flatrock.famousquotequiz.domain.usecase.settings

import com.flatrock.famousquotequiz.domain.model.QuizMode
import com.flatrock.famousquotequiz.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveQuizModeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<QuizMode> = settingsRepository.observeQuizMode()
}
