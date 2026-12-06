package com.flatrock.famousquotequiz.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_session")
internal data class QuizSessionEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val json: String,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}
