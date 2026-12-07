package com.flatrock.famousquotequiz.ui.profile

import androidx.annotation.StringRes
import com.flatrock.famousquotequiz.domain.model.PlayerStats
import com.flatrock.famousquotequiz.domain.model.User
import com.flatrock.famousquotequiz.ui.mvi.UiEffect
import com.flatrock.famousquotequiz.ui.mvi.UiIntent
import com.flatrock.famousquotequiz.ui.mvi.UiState

sealed interface ProfileLoad {
    data object Loading : ProfileLoad
    data class Loaded(val user: User) : ProfileLoad
    data class Failed(@param:StringRes val messageRes: Int) : ProfileLoad
}

data class ProfileState(
    val profile: ProfileLoad = ProfileLoad.Loading,
    val stats: PlayerStats = PlayerStats(),
    val showLogoutConfirmation: Boolean = false,
    val isLoggingOut: Boolean = false,
) : UiState

sealed interface ProfileIntent : UiIntent {
    data object Retry : ProfileIntent
    data object LogoutClicked : ProfileIntent
    data object LogoutConfirmed : ProfileIntent
    data object LogoutCancelled : ProfileIntent
}

sealed interface ProfileEffect : UiEffect
