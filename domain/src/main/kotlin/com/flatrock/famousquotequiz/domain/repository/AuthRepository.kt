package com.flatrock.famousquotequiz.domain.repository

import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(username: String, password: String): DataResult<User>

    suspend fun hasStoredSession(): Boolean
    fun observeIsLoggedIn(): Flow<Boolean>
    suspend fun getCurrentUser(): DataResult<User>
    suspend fun logout()
}
