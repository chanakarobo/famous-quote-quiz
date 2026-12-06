package com.flatrock.famousquotequiz.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class QuoteDto(
    val id: Int,
    val quote: String,
    val author: String,
)

@Serializable
internal data class QuotesResponseDto(
    val quotes: List<QuoteDto>,
    val total: Int,
    val skip: Int,
    val limit: Int,
)
