package com.flatrock.famousquotequiz.ui.main

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.ui.mvi.CollectEffects
import com.flatrock.famousquotequiz.ui.navigation.ProfileRoute
import com.flatrock.famousquotequiz.ui.navigation.QuizRoute
import com.flatrock.famousquotequiz.ui.navigation.SettingsRoute
import androidx.compose.ui.tooling.preview.Preview
import com.flatrock.famousquotequiz.ui.profile.ProfileScreen
import com.flatrock.famousquotequiz.ui.quiz.QuizScreen
import com.flatrock.famousquotequiz.ui.settings.SettingsScreen
import com.flatrock.famousquotequiz.ui.theme.FamousQuoteQuizTheme

private data class Tab(
    val route: Any,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
)

private val tabs = listOf(
    Tab(QuizRoute, R.string.tab_quiz, Icons.Filled.Home),
    Tab(SettingsRoute, R.string.tab_settings, Icons.Filled.Settings),
    Tab(ProfileRoute, R.string.tab_profile, Icons.Filled.Person),
)

@Composable
fun MainScreen(
    onLoggedOut: () -> Unit,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    // one snackbar host for every tab
    val snackBarHostState = remember { SnackbarHostState() }
    var messageRes by remember { mutableStateOf<Int?>(null) }

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is MainEffect.ShowMessage -> messageRes = effect.messageRes
            MainEffect.NavigateToLogin -> onLoggedOut()
        }
    }

    messageRes?.let { res ->
        val text = stringResource(res)
        LaunchedEffect(res) {
            snackBarHostState.showSnackbar(text)
            messageRes = null
        }
    }

    // badge goes away after the Profile tab opened
    val onProfileTab = destination?.hasRoute<ProfileRoute>() == true
    LaunchedEffect(onProfileTab, state.showProfileBadge) {
        if (onProfileTab && state.showProfileBadge) viewModel.onIntent(MainIntent.ProfileOpened)
    }

    MainContent(
        showProfileBadge = state.showProfileBadge,
        isSelected = { route -> destination?.hasRoute(route::class) == true },
        onTabClick = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        snackBarHostState = snackBarHostState,
    ) {
        NavHost(navController = navController, startDestination = QuizRoute) {
            composable<QuizRoute> { QuizScreen() }
            composable<SettingsRoute> { SettingsScreen() }
            composable<ProfileRoute> { ProfileScreen() }
        }
    }
}

@Composable
private fun MainContent(
    showProfileBadge: Boolean,
    isSelected: (Any) -> Boolean,
    onTabClick: (Any) -> Unit,
    snackBarHostState: SnackbarHostState,
    content: @Composable () -> Unit,
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    @Composable
    fun TabIcon(tab: Tab) {
        if (tab.route == ProfileRoute && showProfileBadge) {
            BadgedBox(badge = { Badge() }) { Icon(tab.icon, contentDescription = null) }
        } else {
            Icon(tab.icon, contentDescription = null)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) },
        bottomBar = {
            if (!isLandscape) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = isSelected(tab.route),
                            onClick = { onTabClick(tab.route) },
                            icon = { TabIcon(tab) },
                            label = { Text(stringResource(tab.labelRes)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Row(Modifier.padding(innerPadding)) {
            if (isLandscape) {
                NavigationRail {
                    tabs.forEach { tab ->
                        NavigationRailItem(
                            selected = isSelected(tab.route),
                            onClick = { onTabClick(tab.route) },
                            icon = { TabIcon(tab) },
                            label = { Text(stringResource(tab.labelRes)) },
                        )
                    }
                }
            }
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainContentPreview() {
    FamousQuoteQuizTheme {
        MainContent(
            showProfileBadge = true,
            isSelected = { it == QuizRoute },
            onTabClick = {},
            snackBarHostState = remember { SnackbarHostState() },
        ) { QuizScreen() }
    }
}
