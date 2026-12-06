package com.flatrock.famousquotequiz.data.repository

import com.flatrock.famousquotequiz.data.local.dao.QuoteDao
import com.flatrock.famousquotequiz.data.mapper.toDomain
import com.flatrock.famousquotequiz.data.mapper.toEntity
import com.flatrock.famousquotequiz.data.remote.QuizApi
import com.flatrock.famousquotequiz.data.remote.dto.QuoteDto
import com.flatrock.famousquotequiz.data.remote.dto.QuotesResponseDto
import com.flatrock.famousquotequiz.data.remote.safeApiCall
import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.error.DomainError
import com.flatrock.famousquotequiz.domain.model.Quote
import com.flatrock.famousquotequiz.domain.repository.QuoteRepository
import javax.inject.Inject

internal class QuoteRepositoryImpl @Inject constructor(
    private val quizApi: QuizApi,
    private val quoteDao: QuoteDao,
) : QuoteRepository {

    override suspend fun hasQuotes(): Boolean = quoteDao.count() > 0

    override suspend fun syncQuotes(): DataResult<Unit> {
        val downloaded = mutableListOf<QuoteDto>()
        var skip = 0
        do {
            val page = when (val result = fetchPage(skip)) {
                is DataResult.Success -> result.data
                is DataResult.Failure -> return result
            }
            downloaded += page.quotes
            skip += page.quotes.size
        } while (page.quotes.isNotEmpty() && skip < page.total)

        // saved only when every page arrived: the database holds either no quotes or all of them
        // never a half-downloaded set.
        quoteDao.replaceAll(downloaded.map { it.toEntity() })
        return DataResult.Success(Unit)
    }

    override suspend fun getRandomQuotes(count: Int): List<Quote> =
        quoteDao.getRandom(count).map { it.toDomain() }

    override suspend fun getAuthors(): List<String> = quoteDao.getAuthors()

    // the server fails randomly now and then, so a server error gets a couple more tries
    private suspend fun fetchPage(skip: Int): DataResult<QuotesResponseDto> {
        var result: DataResult<QuotesResponseDto> = DataResult.Failure(DomainError.Server)
        repeat(MAX_ATTEMPTS_PER_PAGE) {
            result = safeApiCall { quizApi.quotes(limit = PAGE_SIZE, skip = skip) }
            val failure = result as? DataResult.Failure
            if (failure == null || failure.error != DomainError.Server) return result
        }
        return result
    }

    private companion object {
        const val PAGE_SIZE = 100
        const val MAX_ATTEMPTS_PER_PAGE = 3
    }
}
