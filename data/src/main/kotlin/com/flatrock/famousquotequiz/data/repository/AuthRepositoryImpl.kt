package com.flatrock.famousquotequiz.data.repository

import com.flatrock.famousquotequiz.data.auth.SecureTokenStorage
import com.flatrock.famousquotequiz.data.auth.Tokens
import com.flatrock.famousquotequiz.data.mapper.toDomain
import com.flatrock.famousquotequiz.data.remote.AuthApi
import com.flatrock.famousquotequiz.data.remote.QuizApi
import com.flatrock.famousquotequiz.data.remote.dto.LoginRequestDto
import com.flatrock.famousquotequiz.data.remote.safeApiCall
import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.error.DomainError
import com.flatrock.famousquotequiz.domain.model.User
import com.flatrock.famousquotequiz.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val quizApi: QuizApi,
    private val tokenStorage: SecureTokenStorage,
) : AuthRepository {


    override suspend fun login(username: String, password: String): DataResult<User> =
        safeApiCall(on401 = DomainError.InvalidCredentials) {
            val response = authApi.login(LoginRequestDto(username, password))
            tokenStorage.save(Tokens(response.accessToken, response.refreshToken))
            response.user.toDomain()
        }

    override suspend fun hasStoredSession(): Boolean = tokenStorage.read() != null

    override fun observeIsLoggedIn(): Flow<Boolean> =
        tokenStorage.tokens.map { it != null }.distinctUntilChanged()

    override suspend fun getCurrentUser(): DataResult<User> =
        safeApiCall { quizApi.me().toDomain() }

    override suspend fun logout() = tokenStorage.clear()
}
