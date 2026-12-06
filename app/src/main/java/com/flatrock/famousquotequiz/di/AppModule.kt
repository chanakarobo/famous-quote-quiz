package com.flatrock.famousquotequiz.di

import android.content.Context
import com.flatrock.famousquotequiz.data.di.BaseUrl
import com.flatrock.famousquotequiz.domain.event.AppEventBus
import com.flatrock.famousquotequiz.domain.event.DefaultAppEventBus
import com.flatrock.famousquotequiz.mockserver.MockServerConfig
import com.flatrock.famousquotequiz.mockserver.MockServerInterceptor
import com.flatrock.famousquotequiz.mockserver.NetworkSimulator
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import okhttp3.Interceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindingsModule {

    @Binds
    abstract fun bindEventBus(impl: DefaultAppEventBus): AppEventBus
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @BaseUrl
    fun provideBaseUrl(): String = MockServerConfig.BASE_URL

    @Provides
    @Singleton
    fun provideNetworkSimulator(): NetworkSimulator = NetworkSimulator()

    @Provides
    @Singleton
    @IntoSet
    fun provideMockServerInterceptor(
        @ApplicationContext context: Context,
        networkSimulator: NetworkSimulator,
    ): Interceptor = MockServerInterceptor(context, networkSimulator)
}
