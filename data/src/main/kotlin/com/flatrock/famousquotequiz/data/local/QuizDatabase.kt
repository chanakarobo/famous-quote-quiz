package com.flatrock.famousquotequiz.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.flatrock.famousquotequiz.data.local.dao.QuizSessionDao
import com.flatrock.famousquotequiz.data.local.dao.QuoteDao
import com.flatrock.famousquotequiz.data.local.entity.QuizSessionEntity
import com.flatrock.famousquotequiz.data.local.entity.QuoteEntity

@Database(
    entities = [QuoteEntity::class, QuizSessionEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class QuizDatabase : RoomDatabase() {
    abstract fun quoteDao(): QuoteDao
    abstract fun quizSessionDao(): QuizSessionDao
}
