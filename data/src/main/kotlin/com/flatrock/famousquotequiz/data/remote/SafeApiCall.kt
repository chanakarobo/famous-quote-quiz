package com.flatrock.famousquotequiz.data.remote

import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.error.DomainError
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

internal suspend fun <T> safeApiCall(
    on401: DomainError = DomainError.SessionExpired,
    call: suspend () -> T,
): DataResult<T> = try {
    DataResult.Success(call())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    DataResult.Failure(if (e.code() == 401) on401 else DomainError.Server)
} catch (e: TransientAuthException) {
    DataResult.Failure(DomainError.Server)
} catch (e: IOException) {
    DataResult.Failure(DomainError.NoConnection)
} catch (e: SerializationException) {
    DataResult.Failure(DomainError.Server)
}
