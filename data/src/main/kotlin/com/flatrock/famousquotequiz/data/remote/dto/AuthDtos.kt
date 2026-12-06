package com.flatrock.famousquotequiz.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequestDto(val username: String, val password: String)

@Serializable
internal data class RefreshRequestDto(val refreshToken: String)

@Serializable
internal data class UserDto(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
)

@Serializable
internal data class LoginResponseDto(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
internal data class TokenResponseDto(
    val accessToken: String,
    val refreshToken: String,
)
