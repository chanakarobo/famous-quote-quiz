package com.flatrock.famousquotequiz.domain.model

sealed interface Answer {
    // Binary mode: Yes or No
    data class YesNo(val isYes: Boolean) : Answer

    // Multiple choice mode: the chosen author
    data class Choice(val author: String) : Answer
}

data class AnswerResult(
    val isCorrect: Boolean,
    val correctAuthor: String,
)
