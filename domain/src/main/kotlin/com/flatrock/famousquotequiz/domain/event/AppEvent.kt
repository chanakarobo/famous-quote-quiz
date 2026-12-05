package com.flatrock.famousquotequiz.domain.event

sealed interface AppEvent {

    data class LoggedOut(val reason: LogoutReason) : AppEvent

    data object QuizRestarted : AppEvent

    data class QuizCompleted(val score: Int, val totalQuestions: Int) : AppEvent
}

enum class LogoutReason {
    USER_REQUESTED,

    // Access token expired and could not be refreshed
    SESSION_EXPIRED,
}
