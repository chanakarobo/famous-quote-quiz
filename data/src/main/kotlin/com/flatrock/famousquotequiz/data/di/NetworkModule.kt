package com.flatrock.famousquotequiz.data.di

import com.flatrock.famousquotequiz.data.remote.AuthApi
import com.flatrock.famousquotequiz.data.remote.AuthInterceptor
import com.flatrock.famousquotequiz.data.remote.QuizApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    // if server added unknown keys just ignore it
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    @PublicClient
    fun providePublicClient(serverInterceptors: Set<@JvmSuppressWildcards Interceptor>): OkHttpClient =
        OkHttpClient.Builder()
            .apply { serverInterceptors.forEach(::addInterceptor) }
            .build()

    @Provides
    @Singleton
    @AuthenticatedClient
    fun provideAuthenticatedClient(
        authInterceptor: AuthInterceptor,
        serverInterceptors: Set<@JvmSuppressWildcards Interceptor>,
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .apply { serverInterceptors.forEach(::addInterceptor) }
            .build()

    @Provides
    @Singleton
    fun provideAuthApi(
        @PublicClient client: OkHttpClient,
        @BaseUrl baseUrl: String,
        json: Json,
    ): AuthApi = retrofit(client, baseUrl, json).create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideQuizApi(
        @AuthenticatedClient client: OkHttpClient,
        @BaseUrl baseUrl: String,
        json: Json,
    ): QuizApi = retrofit(client, baseUrl, json).create(QuizApi::class.java)

    private fun retrofit(client: OkHttpClient, baseUrl: String, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
