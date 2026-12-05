package com.flatrock.famousquotequiz.domain.repository

import com.flatrock.famousquotequiz.domain.model.QuizSession
import kotlinx.coroutines.flow.Flow

interface QuizSessionRepository {
   // emit the current session
    fun observeSession(): Flow<QuizSession?>
    suspend fun getSession(): QuizSession?
    suspend fun saveSession(session: QuizSession)
    // to avoid race condition multiple taps can change answer in wrong way
    suspend fun updateSession(transform: (QuizSession) -> QuizSession): QuizSession?
    suspend fun clearSession()
}
