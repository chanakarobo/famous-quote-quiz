package com.flatrock.famousquotequiz.domain.error

sealed interface DomainError {
    data object NoConnection : DomainError

    data object InvalidCredentials : DomainError

    data object SessionExpired : DomainError

    data object Server : DomainError
}
