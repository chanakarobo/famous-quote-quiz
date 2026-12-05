package com.flatrock.famousquotequiz.domain.usecase.auth

import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.model.User
import com.flatrock.famousquotequiz.domain.repository.AuthRepository
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): DataResult<User> = authRepository.getCurrentUser()
}
