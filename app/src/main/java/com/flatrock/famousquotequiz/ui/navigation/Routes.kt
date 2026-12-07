package com.flatrock.famousquotequiz.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object LoginRoute

@Serializable
data object MainRoute

// Tabs inside Main
@Serializable
data object QuizRoute

@Serializable
data object SettingsRoute

@Serializable
data object ProfileRoute
