package com.flatrock.famousquotequiz.data.mapper

import com.flatrock.famousquotequiz.data.local.entity.QuoteEntity
import com.flatrock.famousquotequiz.data.remote.dto.QuoteDto
import com.flatrock.famousquotequiz.domain.model.Quote

internal fun QuoteDto.toEntity(): QuoteEntity = QuoteEntity(id = id, text = quote, author = author)

internal fun QuoteEntity.toDomain(): Quote = Quote(id = id, text = text, author = author)
