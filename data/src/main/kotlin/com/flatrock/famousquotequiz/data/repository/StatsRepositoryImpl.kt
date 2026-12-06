package com.flatrock.famousquotequiz.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.flatrock.famousquotequiz.data.di.AppPrefs
import com.flatrock.famousquotequiz.domain.model.PlayerStats
import com.flatrock.famousquotequiz.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class StatsRepositoryImpl @Inject constructor(
    @param:AppPrefs private val dataStore: DataStore<Preferences>,
) : StatsRepository {

    override fun observeStats(): Flow<PlayerStats> = dataStore.data
        .map { it.toStats() }
        .distinctUntilChanged()


    override suspend fun recordCompletedSession(score: Int) {
        dataStore.edit { preferences ->
            val updated = preferences.toStats().withCompletedSession(score)
            preferences[SESSIONS_PLAYED] = updated.sessionsPlayed
            preferences[BEST_SCORE] = updated.bestScore
            // switches the Profile badge on
            preferences[HAS_UNSEEN_RESULT] = true
        }
    }

    override fun observeHasUnseenResult(): Flow<Boolean> = dataStore.data
        .map { it[HAS_UNSEEN_RESULT] ?: false }
        .distinctUntilChanged()

    override suspend fun markResultSeen() {
        dataStore.edit { it[HAS_UNSEEN_RESULT] = false }
    }

    private fun Preferences.toStats() = PlayerStats(
        sessionsPlayed = this[SESSIONS_PLAYED] ?: 0,
        bestScore = this[BEST_SCORE] ?: 0,
    )

    private companion object {
        val SESSIONS_PLAYED = intPreferencesKey("sessions_played")
        val BEST_SCORE = intPreferencesKey("best_score")
        val HAS_UNSEEN_RESULT = booleanPreferencesKey("has_unseen_result")
    }
}
