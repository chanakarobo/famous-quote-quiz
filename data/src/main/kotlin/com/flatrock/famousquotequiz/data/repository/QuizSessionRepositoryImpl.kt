package com.flatrock.famousquotequiz.data.repository

import com.flatrock.famousquotequiz.data.local.dao.QuizSessionDao
import com.flatrock.famousquotequiz.data.local.entity.QuizSessionEntity
import com.flatrock.famousquotequiz.data.local.session.StoredSession
import com.flatrock.famousquotequiz.data.mapper.toDomain
import com.flatrock.famousquotequiz.data.mapper.toStored
import com.flatrock.famousquotequiz.domain.model.QuizSession
import com.flatrock.famousquotequiz.domain.repository.QuizSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class QuizSessionRepositoryImpl @Inject constructor(
    private val dao: QuizSessionDao,
    private val json: Json,
) : QuizSessionRepository {

    private val mutex = Mutex()

    override fun observeSession(): Flow<QuizSession?> = dao.observeJson().map(::decode)

    override suspend fun getSession(): QuizSession? = decode(dao.getJson())

    override suspend fun saveSession(session: QuizSession) {
        mutex.withLock { write(session) }
    }

    override suspend fun updateSession(transform: (QuizSession) -> QuizSession): QuizSession? =
        mutex.withLock {
            val current = decode(dao.getJson()) ?: return@withLock null
            transform(current).also { write(it) }
        }

    override suspend fun clearSession() {
        mutex.withLock { dao.clear() }
    }

    private suspend fun write(session: QuizSession) {
        val text = json.encodeToString(StoredSession.serializer(), session.toStored())
        dao.save(QuizSessionEntity(json = text))
    }

    private fun decode(text: String?): QuizSession? {
        if (text == null) return null
        return try {
            json.decodeFromString(StoredSession.serializer(), text).toDomain()
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}
