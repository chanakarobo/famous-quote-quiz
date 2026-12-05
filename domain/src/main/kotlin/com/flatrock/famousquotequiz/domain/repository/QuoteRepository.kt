package com.flatrock.famousquotequiz.domain.repository

import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.model.Quote

interface QuoteRepository {
    suspend fun hasQuotes(): Boolean
    // downloads all quotes from the API and stores them locally
    suspend fun syncQuotes(): DataResult<Unit>
    suspend fun getRandomQuotes(count: Int): List<Quote>
    suspend fun getAuthors(): List<String>
}
