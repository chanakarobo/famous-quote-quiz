package com.flatrock.famousquotequiz.data.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class PublicClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class AuthenticatedClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class TokenStore

@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class AppPrefs
