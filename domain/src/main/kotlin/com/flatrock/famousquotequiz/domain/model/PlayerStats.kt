package com.flatrock.famousquotequiz.domain.model

data class PlayerStats(
    val sessionsPlayed: Int = 0,
    val bestScore: Int = 0,
) {
    fun withCompletedSession(score: Int): PlayerStats = copy(
        sessionsPlayed = sessionsPlayed + 1,
        bestScore = maxOf(bestScore, score),
    )
}
