package com.flatrock.famousquotequiz.domain.quiz

import com.flatrock.famousquotequiz.domain.model.Question
import com.flatrock.famousquotequiz.domain.model.QuizMode
import com.flatrock.famousquotequiz.domain.model.Quote
import javax.inject.Inject
import kotlin.random.Random

class QuestionGenerator(private val random: Random) {

    @Inject
    constructor() : this(Random.Default)

    fun generate(quotes: List<Quote>, authors: List<String>, mode: QuizMode): List<Question> {
        val distinctAuthors = authors.distinct()
        require(distinctAuthors.size >= minimumAuthors(mode)) {
            "Mode $mode needs at least ${minimumAuthors(mode)} distinct authors, got ${distinctAuthors.size}"
        }
        return quotes.map { quote ->
            val wrongAuthors = distinctAuthors.filter { it != quote.author }
            when (mode) {
                QuizMode.BINARY -> binaryQuestion(quote, wrongAuthors)
                QuizMode.MULTIPLE_CHOICE -> multipleChoiceQuestion(quote, wrongAuthors)
            }
        }
    }

    // suggests the right author about half of the time, so "Yes" and "No" are equally likely
    private fun binaryQuestion(quote: Quote, wrongAuthors: List<String>): Question.Binary {
        val suggestCorrect = random.nextBoolean()
        val suggested = if (suggestCorrect) quote.author else wrongAuthors.random(random)
        return Question.Binary(quote, suggestedAuthor = suggested)
    }

    // The right author plus two different wrong ones
    private fun multipleChoiceQuestion(quote: Quote, wrongAuthors: List<String>): Question.MultipleChoice {
        val options = (wrongAuthors.shuffled(random).take(WRONG_OPTIONS) + quote.author).shuffled(random)
        return Question.MultipleChoice(quote, options)
    }

    companion object {
        private const val WRONG_OPTIONS = 2

        // Distinct authors needed so every question has enough different wrong options
        fun minimumAuthors(mode: QuizMode): Int = when (mode) {
            QuizMode.BINARY -> 2
            QuizMode.MULTIPLE_CHOICE -> WRONG_OPTIONS + 1
        }
    }
}
