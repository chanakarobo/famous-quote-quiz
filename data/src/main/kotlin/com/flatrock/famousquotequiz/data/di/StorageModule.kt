package com.flatrock.famousquotequiz.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.flatrock.famousquotequiz.data.local.QuizDatabase
import com.flatrock.famousquotequiz.data.local.dao.QuizSessionDao
import com.flatrock.famousquotequiz.data.local.dao.QuoteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object StorageModule {

    // Only one DataStore instance exist per file so it should be @Singleton
    @Provides
    @Singleton
    @TokenStore
    fun provideTokenDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("secure_tokens") },
        )

    @Provides
    @Singleton
    @AppPrefs
    fun provideAppPrefsDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("app_prefs") },
        )

    // Both tables hold data that can be rebuilt (quotes are downloaded again, a quiz is
    // restarted), so on a version change without a migration the database is simply recreated.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): QuizDatabase =
        Room.databaseBuilder(context, QuizDatabase::class.java, "quiz.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideQuoteDao(database: QuizDatabase): QuoteDao = database.quoteDao()

    @Provides
    fun provideQuizSessionDao(database: QuizDatabase): QuizSessionDao = database.quizSessionDao()
}
