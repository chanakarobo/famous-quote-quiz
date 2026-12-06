package com.flatrock.famousquotequiz.data.remote

import com.flatrock.famousquotequiz.data.auth.SecureTokenStorage
import com.flatrock.famousquotequiz.data.auth.Tokens
import com.flatrock.famousquotequiz.data.remote.dto.RefreshRequestDto
import com.flatrock.famousquotequiz.domain.event.AppEvent
import com.flatrock.famousquotequiz.domain.event.AppEventBus
import com.flatrock.famousquotequiz.domain.event.LogoutReason
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

internal class TransientAuthException(message: String) : IOException(message)

internal class AuthInterceptor @Inject constructor(
    private val tokenStorage: SecureTokenStorage,
    private val authApi: AuthApi,
    private val eventBus: AppEventBus,
) : Interceptor {

    private val refreshLock = Any()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val tokens = runBlocking { tokenStorage.read() }

        val response = chain.proceed(request.withBearer(tokens?.accessToken))
        if (response.code != HTTP_UNAUTHORIZED || tokens == null) return response

        // 401 the access token expired. get  a new one and try again, once.
        val newAccessToken = try {
            refreshAccessToken(failedAccessToken = tokens.accessToken)
        } catch (e: IOException) {
            response.close()
            throw e
        }

        // null = the session is over
        if (newAccessToken == null) return response

        response.close()
        return chain.proceed(request.withBearer(newAccessToken))
    }

    // returns the new access token, or null when the session ended.
    private fun refreshAccessToken(failedAccessToken: String): String? = synchronized(refreshLock) {
        val current = runBlocking { tokenStorage.read() } ?: return null

        // another request got here first and already refreshed so just use its token
        if (current.accessToken != failedAccessToken) return current.accessToken

        refreshWithRetry(current.refreshToken)
    }

    private fun refreshWithRetry(refreshToken: String): String? {
        repeat(MAX_REFRESH_ATTEMPTS) {
            try {
                val response = runBlocking { authApi.refresh(RefreshRequestDto(refreshToken)) }
                runBlocking { tokenStorage.save(Tokens(response.accessToken, response.refreshToken)) }
                return response.accessToken
            } catch (e: HttpException) {
                if (e.code() == HTTP_UNAUTHORIZED) {
                    endSession()
                    return null
                }
            } catch (e: SerializationException) {

            }
        }
        throw TransientAuthException("Could not refresh the session, the server keeps failing")
    }

    private fun endSession() {
        runBlocking {
            tokenStorage.clear()
            eventBus.publish(AppEvent.LoggedOut(LogoutReason.SESSION_EXPIRED))
        }
    }

    private fun Request.withBearer(accessToken: String?): Request =
        if (accessToken == null) this else newBuilder().header("Authorization", "Bearer $accessToken").build()

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
        const val MAX_REFRESH_ATTEMPTS = 3
    }
}
