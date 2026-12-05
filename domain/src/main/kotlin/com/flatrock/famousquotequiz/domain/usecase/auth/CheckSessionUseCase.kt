package com.flatrock.famousquotequiz.domain.usecase.auth

import com.flatrock.famousquotequiz.domain.repository.AuthRepository
import javax.inject.Inject

class CheckSessionUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    // check stored session already has otherwise user need to be login
    suspend operator fun invoke(): Boolean = authRepository.hasStoredSession()
}
