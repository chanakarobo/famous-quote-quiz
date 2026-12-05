package com.flatrock.famousquotequiz.domain.usecase.quotes

import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.repository.QuoteRepository
import javax.inject.Inject

class EnsureQuotesAvailableUseCase @Inject constructor(
    private val quoteRepository: QuoteRepository,
) {
    suspend operator fun invoke(): DataResult<Unit> {
        if(quoteRepository.hasQuotes()){
            return DataResult.Success(data = Unit)
        }
        return quoteRepository.syncQuotes()
    }
}
