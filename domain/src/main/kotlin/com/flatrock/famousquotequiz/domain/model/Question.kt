package com.flatrock.famousquotequiz.domain.model

sealed interface Question {
    val quote: Quote

    val correctAuthor: String
        get() = quote.author

    fun isCorrect(answer: Answer): Boolean

    data class Binary(
        override val quote: Quote,
        val suggestedAuthor: String,
    ) : Question {
        override fun isCorrect(answer: Answer): Boolean {
            // Throw the exception if given answer not valid
            require(answer is Answer.YesNo) { "Binary question needs a YesNo answer, got $answer" }
            return answer.isYes == (suggestedAuthor == quote.author)
        }
    }

    data class MultipleChoice(
        override val quote: Quote,
        val options: List<String>,
    ) : Question {
        override fun isCorrect(answer: Answer): Boolean {
            // Throw the exception if given answer not valid
            require(answer is Answer.Choice) { "Multiple choice question needs a Choice answer, got $answer" }
            return answer.author == quote.author
        }
    }
}
