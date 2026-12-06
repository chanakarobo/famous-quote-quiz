
package com.flatrock.famousquotequiz.mockserver.model

import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequest(val username: String, val password: String)

@Serializable
internal data class RefreshRequest(val refreshToken: String)

@Serializable
internal data class UserJson(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
)

@Serializable
internal data class LoginResponse(
    val user: UserJson,
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
internal data class TokenResponse(val accessToken: String, val refreshToken: String)

@Serializable
internal data class QuoteJson(val id: Int, val quote: String, val author: String)

@Serializable
internal data class QuotesResponse(
    val quotes: List<QuoteJson>,
    val total: Int,
    val skip: Int,
    val limit: Int,
)

@Serializable
internal data class ErrorResponse(val message: String)
