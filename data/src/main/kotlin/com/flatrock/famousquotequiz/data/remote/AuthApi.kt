package com.flatrock.famousquotequiz.data.remote

import com.flatrock.famousquotequiz.data.remote.dto.LoginRequestDto
import com.flatrock.famousquotequiz.data.remote.dto.LoginResponseDto
import com.flatrock.famousquotequiz.data.remote.dto.RefreshRequestDto
import com.flatrock.famousquotequiz.data.remote.dto.TokenResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

// these endpoints use client without AuthInterceptor
internal interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): LoginResponseDto

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequestDto): TokenResponseDto
}
