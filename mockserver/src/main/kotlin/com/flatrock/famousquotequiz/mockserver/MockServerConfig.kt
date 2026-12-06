package com.flatrock.famousquotequiz.mockserver

object MockServerConfig {
    const val HOST = "mock.famousquotequiz.local"
    const val BASE_URL = "https://$HOST/"

    internal const val USERNAME = "candidate"
    internal const val PASSWORD = "quiz2026"

    internal const val ACCESS_TOKEN_LIFETIME_MS = 60_000L
    internal const val MIN_DELAY_MS = 300L
    internal const val MAX_DELAY_MS = 1500L
    internal const val FAILURE_RATE_PERCENT = 10

    internal const val DEFAULT_PAGE_SIZE = 30

    internal const val QUOTES_ASSET = "mockserver/quotes.json"
}
