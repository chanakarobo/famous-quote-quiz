package com.flatrock.famousquotequiz.mockserver

import android.content.SharedPreferences
import com.flatrock.famousquotequiz.mockserver.model.TokenResponse
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class MockTokenStore(
    private val refreshTokenStorage: SharedPreferences,
    private val clock: () -> Long,
) {
    private val accessTokenExpiry = ConcurrentHashMap<String, Long>()
    private val refreshTokenLock = Any()

    fun issueTokens(): TokenResponse {
        val accessToken = newToken()
        accessTokenExpiry[accessToken] = clock() + MockServerConfig.ACCESS_TOKEN_LIFETIME_MS

        val refreshToken = newToken()
        synchronized(refreshTokenLock) {
            saveRefreshTokens(loadRefreshTokens() + refreshToken)
        }
        return TokenResponse(accessToken, refreshToken)
    }

    fun isAccessTokenValid(token: String): Boolean {
        val expiresAt = accessTokenExpiry[token] ?: return false
        if (clock() >= expiresAt) {
            accessTokenExpiry.remove(token)
            return false
        }
        return true
    }

    fun refresh(refreshToken: String): TokenResponse? {
        val wasValid = synchronized(refreshTokenLock) {
            val tokens = loadRefreshTokens()
            if (refreshToken in tokens) {
                saveRefreshTokens(tokens - refreshToken)
                true
            } else {
                false
            }
        }
        return if (wasValid) issueTokens() else null
    }

    private fun newToken(): String = UUID.randomUUID().toString()

    private fun loadRefreshTokens(): Set<String> =
        refreshTokenStorage.getStringSet(KEY_REFRESH_TOKENS, emptySet()).orEmpty().toSet()

    private fun saveRefreshTokens(tokens: Set<String>) {
        refreshTokenStorage.edit().putStringSet(KEY_REFRESH_TOKENS, tokens).commit()
    }

    private companion object {
        const val KEY_REFRESH_TOKENS = "refresh_tokens"
    }
}
