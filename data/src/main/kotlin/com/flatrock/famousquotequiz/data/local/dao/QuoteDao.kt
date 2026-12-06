package com.flatrock.famousquotequiz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.flatrock.famousquotequiz.data.local.entity.QuoteEntity

@Dao
internal abstract class QuoteDao {

    @Query("SELECT COUNT(*) FROM quotes")
    abstract suspend fun count(): Int

    @Query("SELECT * FROM quotes ORDER BY RANDOM() LIMIT :count")
    abstract suspend fun getRandom(count: Int): List<QuoteEntity>

    @Query("SELECT DISTINCT author FROM quotes")
    abstract suspend fun getAuthors(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertAll(quotes: List<QuoteEntity>)

    @Query("DELETE FROM quotes")
    protected abstract suspend fun deleteAll()

    @Transaction
    open suspend fun replaceAll(quotes: List<QuoteEntity>) {
        deleteAll()
        insertAll(quotes)
    }
}
