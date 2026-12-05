package com.flatrock.famousquotequiz.domain.usecase.auth

import com.flatrock.famousquotequiz.domain.event.AppEvent
import com.flatrock.famousquotequiz.domain.event.AppEventBus
import com.flatrock.famousquotequiz.domain.event.LogoutReason
import com.flatrock.famousquotequiz.domain.repository.AuthRepository
import javax.inject.Inject

/* deletes the tokens and publishes LoggedOut.
data layer publishes the same event when the token refresh fails */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val eventBus: AppEventBus,
) {
    suspend operator fun invoke() {
        authRepository.logout()
        eventBus.publish(AppEvent.LoggedOut(LogoutReason.USER_REQUESTED))
    }
}
