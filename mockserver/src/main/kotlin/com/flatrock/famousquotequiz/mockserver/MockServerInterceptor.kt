package com.flatrock.famousquotequiz.mockserver

import android.content.Context
import android.content.res.AssetManager
import com.flatrock.famousquotequiz.mockserver.model.ErrorResponse
import com.flatrock.famousquotequiz.mockserver.model.LoginRequest
import com.flatrock.famousquotequiz.mockserver.model.LoginResponse
import com.flatrock.famousquotequiz.mockserver.model.QuoteJson
import com.flatrock.famousquotequiz.mockserver.model.QuotesResponse
import com.flatrock.famousquotequiz.mockserver.model.RefreshRequest
import com.flatrock.famousquotequiz.mockserver.model.UserJson
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.io.IOException
import java.net.UnknownHostException
import kotlin.random.Random

class MockServerInterceptor internal constructor(
    private val assets: AssetManager,
    private val tokenStore: MockTokenStore,
    private val networkSimulator: NetworkSimulator,
    private val random: Random,
) : Interceptor {


    constructor(context: Context, networkSimulator: NetworkSimulator) : this(
        assets = context.applicationContext.assets,
        tokenStore = MockTokenStore(
            refreshTokenStorage = context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
            clock = System::currentTimeMillis,
        ),
        networkSimulator = networkSimulator,
        random = Random.Default,
    )

    private val json = Json { ignoreUnknownKeys = true }

    private val quotes: List<QuoteJson> by lazy {
        assets.open(MockServerConfig.QUOTES_ASSET).bufferedReader().use { reader ->
            json.decodeFromString<List<QuoteJson>>(reader.readText())
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != MockServerConfig.HOST) return chain.proceed(request)

        if (networkSimulator.isOffline) throw UnknownHostException("Simulated: no connection")

        simulateLatency(chain)

        if (random.nextInt(100) < MockServerConfig.FAILURE_RATE_PERCENT) {
            return errorResponse(request, 500, "Internal server error (simulated)")
        }

        return try {
            route(request)
        } catch (e: SerializationException) {
            errorResponse(request, 400, "Malformed request body")
        }
    }

    private fun simulateLatency(chain: Interceptor.Chain) {
        Thread.sleep(random.nextLong(MockServerConfig.MIN_DELAY_MS, MockServerConfig.MAX_DELAY_MS + 1))
        if (chain.call().isCanceled()) throw IOException("Canceled")
    }

    private fun route(request: Request): Response {
        val path = request.url.encodedPath
        return when {
            request.method == "POST" && path == "/auth/login" -> login(request)
            request.method == "POST" && path == "/auth/refresh" -> refresh(request)
            request.method == "GET" && path == "/auth/me" -> me(request)
            request.method == "GET" && path == "/quotes" -> quotes(request)
            else -> errorResponse(request, 404, "Not found: ${request.method} $path")
        }
    }

    private fun login(request: Request): Response {
        val body = json.decodeFromString<LoginRequest>(request.bodyAsString())
        if (body.username != MockServerConfig.USERNAME || body.password != MockServerConfig.PASSWORD) {
            return errorResponse(request, 401, "Invalid username or password")
        }
        val tokens = tokenStore.issueTokens()
        return jsonResponse(request, 200, LoginResponse(USER, tokens.accessToken, tokens.refreshToken))
    }

    private fun refresh(request: Request): Response {
        val body = json.decodeFromString<RefreshRequest>(request.bodyAsString())
        val tokens = tokenStore.refresh(body.refreshToken)
            ?: return errorResponse(request, 401, "Invalid or expired refresh token")
        return jsonResponse(request, 200, tokens)
    }

    private fun me(request: Request): Response {
        if (!isAuthorized(request)) return unauthorized(request)
        return jsonResponse(request, 200, USER)
    }

    private fun quotes(request: Request): Response {
        if (!isAuthorized(request)) return unauthorized(request)

        val limit = request.url.queryParameter("limit")?.toIntOrNull() ?: MockServerConfig.DEFAULT_PAGE_SIZE
        val skip = request.url.queryParameter("skip")?.toIntOrNull() ?: 0
        if (limit < 0 || skip < 0) return errorResponse(request, 400, "limit and skip must not be negative")

        val remaining = quotes.drop(skip)
        val page = if (limit == 0) remaining else remaining.take(limit)
        // limit in the response is the number of quotes actually returned
        return jsonResponse(request, 200, QuotesResponse(page, total = quotes.size, skip = skip, limit = page.size))
    }

    private fun isAuthorized(request: Request): Boolean {
        val header = request.header("Authorization") ?: return false
        if (!header.startsWith(BEARER_PREFIX)) return false
        return tokenStore.isAccessTokenValid(header.removePrefix(BEARER_PREFIX))
    }

    private fun unauthorized(request: Request): Response =
        errorResponse(request, 401, "Access token missing or expired")

    private fun errorResponse(request: Request, code: Int, message: String): Response =
        jsonResponse(request, code, ErrorResponse(message))

    private inline fun <reified T> jsonResponse(request: Request, code: Int, body: T): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(reasonPhrase(code))
            .body(json.encodeToString(body).toResponseBody(JSON_MEDIA_TYPE))
            .build()

    private fun Request.bodyAsString(): String {
        val buffer = Buffer()
        body?.writeTo(buffer)
        return buffer.readUtf8()
    }

    private fun reasonPhrase(code: Int): String = when (code) {
        200 -> "OK"
        400 -> "Bad Request"
        401 -> "Unauthorized"
        404 -> "Not Found"
        500 -> "Internal Server Error"
        else -> "Unknown"
    }

    private companion object {
        const val PREFS_NAME = "mock_server_db"
        const val BEARER_PREFIX = "Bearer "
        val JSON_MEDIA_TYPE = "application/json".toMediaType()

        val USER = UserJson(
            id = 1,
            username = MockServerConfig.USERNAME,
            email = "candidate@flatrock.com",
            firstName = "Quiz",
            lastName = "Candidate",
        )
    }
}
