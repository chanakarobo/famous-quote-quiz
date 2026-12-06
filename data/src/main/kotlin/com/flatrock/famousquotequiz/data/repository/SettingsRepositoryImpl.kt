package com.flatrock.famousquotequiz.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.flatrock.famousquotequiz.data.di.AppPrefs
import com.flatrock.famousquotequiz.domain.model.QuizMode
import com.flatrock.famousquotequiz.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class SettingsRepositoryImpl @Inject constructor(
    @param:AppPrefs private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override fun observeQuizMode(): Flow<QuizMode> = dataStore.data
        .map { preferences -> QuizMode.entries.firstOrNull { it.name == preferences[QUIZ_MODE] } ?: QuizMode.DEFAULT }
        .distinctUntilChanged()

    override suspend fun getQuizMode(): QuizMode = observeQuizMode().first()

    override suspend fun setQuizMode(mode: QuizMode) {
        dataStore.edit { it[QUIZ_MODE] = mode.name }
    }

    private companion object {
        val QUIZ_MODE = stringPreferencesKey("quiz_mode")
    }
}
