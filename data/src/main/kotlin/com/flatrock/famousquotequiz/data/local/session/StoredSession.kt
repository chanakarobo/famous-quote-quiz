package com.flatrock.famousquotequiz.data.local.session

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
internal data class StoredSession(
    val mode: String,
    val questions: List<StoredQuestion>,
    val currentIndex: Int,
    val score: Int,
    val pendingResult: StoredResult?,
)

@Serializable
internal data class StoredQuote(val id: Int, val text: String, val author: String)

@Serializable
internal data class StoredResult(val isCorrect: Boolean, val correctAuthor: String)

@Serializable
internal sealed interface StoredQuestion {

    @Serializable
    @SerialName("binary")
    data class Binary(val quote: StoredQuote, val suggestedAuthor: String) : StoredQuestion

    @Serializable
    @SerialName("multiple_choice")
    data class MultipleChoice(val quote: StoredQuote, val options: List<String>) : StoredQuestion
}
