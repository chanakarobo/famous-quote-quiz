package com.flatrock.famousquotequiz.domain.error

sealed interface DataResult<out T> {
    data class Success<out T>(val data: T) : DataResult<T>
    data class Failure(val error: DomainError) : DataResult<Nothing>
}
