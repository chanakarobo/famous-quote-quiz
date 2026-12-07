package com.flatrock.famousquotequiz.domain.model

sealed interface Answer {
    // binary mode: Yes or No
    data class YesNo(val isYes: Boolean) : Answer

    // multiple choice mode: the chosen author
    data class Choice(val author: String) : Answer
}

data class AnswerResult(
    val isCorrect: Boolean,
    val correctAuthor: String,
)
