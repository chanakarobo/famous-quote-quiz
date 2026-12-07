package com.flatrock.famousquotequiz.ui.profile

import androidx.lifecycle.viewModelScope
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.domain.error.DataResult
import com.flatrock.famousquotequiz.domain.error.DomainError
import com.flatrock.famousquotequiz.domain.usecase.auth.GetProfileUseCase
import com.flatrock.famousquotequiz.domain.usecase.auth.LogoutUseCase
import com.flatrock.famousquotequiz.domain.usecase.stats.ObservePlayerStatsUseCase
import com.flatrock.famousquotequiz.ui.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observePlayerStats: ObservePlayerStatsUseCase,
    private val getProfile: GetProfileUseCase,
    private val logout: LogoutUseCase,
) : MviViewModel<ProfileState, ProfileIntent, ProfileEffect>(ProfileState()) {

    init {
        observePlayerStats()
            .onEach { stats -> setState { copy(stats = stats) } }
            .launchIn(viewModelScope)
        loadProfile()
    }

    override fun onIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.Retry -> loadProfile()
            ProfileIntent.LogoutClicked -> setState { copy(showLogoutConfirmation = true) }
            ProfileIntent.LogoutCancelled -> setState { copy(showLogoutConfirmation = false) }
            ProfileIntent.LogoutConfirmed -> confirmLogout()
        }
    }

    private var loadJob: Job? = null

    private fun loadProfile() {
        if (loadJob?.isActive == true) return
        setState { copy(profile = ProfileLoad.Loading) }
        loadJob = viewModelScope.launch {
            val load = when (val result = getProfile()) {
                is DataResult.Success -> ProfileLoad.Loaded(result.data)
                is DataResult.Failure -> ProfileLoad.Failed(result.error.toMessage())
            }
            setState { copy(profile = load) }
        }
    }

    private fun confirmLogout() {
        if (state.value.isLoggingOut) return
        setState { copy(showLogoutConfirmation = false, isLoggingOut = true) }
        viewModelScope.launch { logout() }
    }

    private fun DomainError.toMessage(): Int = when (this) {
        DomainError.NoConnection -> R.string.profile_error_no_connection
        DomainError.InvalidCredentials, DomainError.SessionExpired, DomainError.Server -> R.string.profile_error_server
    }
}
