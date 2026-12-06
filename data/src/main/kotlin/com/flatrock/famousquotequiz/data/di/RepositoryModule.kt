package com.flatrock.famousquotequiz.data.di

import com.flatrock.famousquotequiz.data.repository.AuthRepositoryImpl
import com.flatrock.famousquotequiz.data.repository.QuizSessionRepositoryImpl
import com.flatrock.famousquotequiz.data.repository.QuoteRepositoryImpl
import com.flatrock.famousquotequiz.data.repository.SettingsRepositoryImpl
import com.flatrock.famousquotequiz.data.repository.StatsRepositoryImpl
import com.flatrock.famousquotequiz.domain.repository.AuthRepository
import com.flatrock.famousquotequiz.domain.repository.QuizSessionRepository
import com.flatrock.famousquotequiz.domain.repository.QuoteRepository
import com.flatrock.famousquotequiz.domain.repository.SettingsRepository
import com.flatrock.famousquotequiz.domain.repository.StatsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import okhttp3.Interceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindQuoteRepository(impl: QuoteRepositoryImpl): QuoteRepository

    @Binds
    abstract fun bindQuizSessionRepository(impl: QuizSessionRepositoryImpl): QuizSessionRepository

    @Binds
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    abstract fun bindStatsRepository(impl: StatsRepositoryImpl): StatsRepository

    @Multibinds
    abstract fun serverInterceptors(): Set<@JvmSuppressWildcards Interceptor>
}
