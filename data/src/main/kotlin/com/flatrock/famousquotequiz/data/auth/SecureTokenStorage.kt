package com.flatrock.famousquotequiz.data.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.flatrock.famousquotequiz.data.di.TokenStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
internal class SecureTokenStorage @Inject constructor(
    @param:TokenStore private val dataStore: DataStore<Preferences>,
    private val cipher: TokenCipher,
) {

    val tokens: Flow<Tokens?> = dataStore.data.map { preferences ->
        val access = preferences[ACCESS_TOKEN]?.let(cipher::decrypt)
        val refresh = preferences[REFRESH_TOKEN]?.let(cipher::decrypt)
        if (access != null && refresh != null) Tokens(access, refresh) else null
    }

    suspend fun read(): Tokens? = tokens.first()

    suspend fun save(tokens: Tokens) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = cipher.encrypt(tokens.accessToken)
            preferences[REFRESH_TOKEN] = cipher.encrypt(tokens.refreshToken)
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }
}
