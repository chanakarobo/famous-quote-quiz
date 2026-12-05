package com.flatrock.famousquotequiz.domain.model

data class QuizSession(
    val mode: QuizMode,
    val questions: List<Question>,
    val currentIndex: Int = 0,
    val score: Int = 0,
    val pendingResult: AnswerResult? = null,
) {
    init {
        require(questions.isNotEmpty()) { "A session needs at least one question" }
        require(currentIndex in 0..questions.size) { "currentIndex out of range: $currentIndex" }
        require(score in 0..questions.size) { "score out of range: $score" }
    }

    val totalQuestions: Int get() = questions.size

    val isFinished: Boolean get() = currentIndex >= questions.size

    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)

    val questionNumber: Int get() = (currentIndex + 1).coerceAtMost(totalQuestions)

    val isAwaitingAnswer: Boolean get() = !isFinished && pendingResult == null

    fun answer(answer: Answer): QuizSession {
        if (!isAwaitingAnswer) return this
        val question = questions[currentIndex]
        val correct = question.isCorrect(answer)
        return copy(
            score = if (correct) score + 1 else score,
            pendingResult = AnswerResult(isCorrect = correct, correctAuthor = question.correctAuthor),
        )
    }

    fun proceed(): QuizSession {
        if (pendingResult == null) return this
        return copy(currentIndex = currentIndex + 1, pendingResult = null)
    }

    companion object {
        const val QUESTIONS_PER_SESSION = 10
    }
}
