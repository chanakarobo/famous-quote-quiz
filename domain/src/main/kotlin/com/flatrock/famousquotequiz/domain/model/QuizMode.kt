package com.flatrock.famousquotequiz.domain.model

enum class QuizMode {
    BINARY,
    MULTIPLE_CHOICE;

    companion object {
        val DEFAULT = BINARY
    }
}
