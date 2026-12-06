package com.flatrock.famousquotequiz.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
internal data class QuoteEntity(
    @PrimaryKey val id: Int,
    val text: String,
    val author: String,
)
