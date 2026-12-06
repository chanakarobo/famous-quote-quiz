package com.flatrock.famousquotequiz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.flatrock.famousquotequiz.data.local.entity.QuizSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface QuizSessionDao {

    // emits again every time the row changes null when there is no quiz in progress
    @Query("SELECT json FROM quiz_session WHERE id = ${QuizSessionEntity.SINGLE_ROW_ID}")
    fun observeJson(): Flow<String?>

    @Query("SELECT json FROM quiz_session WHERE id = ${QuizSessionEntity.SINGLE_ROW_ID}")
    suspend fun getJson(): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entity: QuizSessionEntity)

    @Query("DELETE FROM quiz_session")
    suspend fun clear()
}
