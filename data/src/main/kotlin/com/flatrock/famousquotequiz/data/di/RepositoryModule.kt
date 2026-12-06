package com.flatrock.famousquotequiz.data.di

import com.flatrock.famousquotequiz.data.repository.AuthRepositoryImpl
import com.flatrock.famousquotequiz.domain.repository.AuthRepository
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

    @Multibinds
    abstract fun serverInterceptors(): Set<@JvmSuppressWildcards Interceptor>
}
