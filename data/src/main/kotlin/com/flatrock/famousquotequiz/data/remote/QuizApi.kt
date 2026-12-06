package com.flatrock.famousquotequiz.data.remote

import com.flatrock.famousquotequiz.data.remote.dto.QuotesResponseDto
import com.flatrock.famousquotequiz.data.remote.dto.UserDto
import retrofit2.http.GET
import retrofit2.http.Query


internal interface QuizApi {

    @GET("auth/me")
    suspend fun me(): UserDto

    @GET("quotes")
    suspend fun quotes(
        @Query("limit") limit: Int,
        @Query("skip") skip: Int,
    ): QuotesResponseDto
}
