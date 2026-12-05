package com.flatrock.famousquotequiz.domain.repository

import com.flatrock.famousquotequiz.domain.model.PlayerStats
import kotlinx.coroutines.flow.Flow

interface StatsRepository {
    fun observeStats(): Flow<PlayerStats>
    suspend fun recordCompletedSession(score: Int)
    fun observeHasUnseenResult(): Flow<Boolean>
    suspend fun markResultSeen()
}
