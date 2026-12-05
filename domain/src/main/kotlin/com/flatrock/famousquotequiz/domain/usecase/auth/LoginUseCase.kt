package com.flatrock.famousquotequiz.domain.usecase.auth

import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.error.DomainError
import com.flatrock.famousquotequiz.domain.model.User
import com.flatrock.famousquotequiz.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(username: String, password: String): LoginResult {
        val usernameMissing = username.isBlank()
        val passwordMissing = password.isBlank()
        if (usernameMissing || passwordMissing) {
            return LoginResult.InvalidInput(usernameMissing, passwordMissing)
        }
        return when (val result = authRepository.login(username.trim(), password)) {
            is DataResult.Success -> LoginResult.Success(result.data)
            is DataResult.Failure -> LoginResult.Failure(result.error)
        }
    }
}

sealed interface LoginResult {
    data class Success(val user: User) : LoginResult
    data class InvalidInput(val usernameMissing: Boolean, val passwordMissing: Boolean) : LoginResult
    data class Failure(val error: DomainError) : LoginResult
}
