package com.flatrock.famousquotequiz.domain.repository

import com.flatrock.famousquotequiz.domain.model.QuizMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeQuizMode(): Flow<QuizMode>
    suspend fun getQuizMode(): QuizMode
    suspend fun setQuizMode(mode: QuizMode)
}
