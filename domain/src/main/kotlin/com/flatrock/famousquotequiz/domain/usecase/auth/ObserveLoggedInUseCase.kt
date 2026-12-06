package com.flatrock.famousquotequiz.domain.usecase.auth

import com.flatrock.famousquotequiz.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveLoggedInUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<Boolean> = authRepository.observeIsLoggedIn()
}
