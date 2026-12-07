package com.flatrock.famousquotequiz.ui.main

import androidx.lifecycle.viewModelScope
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.domain.event.AppEvent
import com.flatrock.famousquotequiz.domain.event.AppEventBus
import com.flatrock.famousquotequiz.domain.usecase.auth.ObserveLoggedInUseCase
import com.flatrock.famousquotequiz.domain.usecase.stats.MarkProfileSeenUseCase
import com.flatrock.famousquotequiz.domain.usecase.stats.ObserveProfileBadgeUseCase
import com.flatrock.famousquotequiz.ui.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class MainViewModel @Inject constructor(
    observeLoggedIn: ObserveLoggedInUseCase,
    observeProfileBadge: ObserveProfileBadgeUseCase,
    eventBus: AppEventBus,
    private val markProfileSeen: MarkProfileSeenUseCase,
) : MviViewModel<MainState, MainIntent, MainEffect>(MainState()) {

    init {
        observeLoggedIn()
            .filter { loggedIn -> !loggedIn }
            .onEach { sendEffect(MainEffect.NavigateToLogin) }
            .launchIn(viewModelScope)

        observeProfileBadge()
            .onEach { visible -> setState { copy(showProfileBadge = visible) } }
            .launchIn(viewModelScope)

        eventBus.events
            .filter { it is AppEvent.QuizRestarted }
            .onEach { sendEffect(MainEffect.ShowMessage(R.string.new_quiz_started)) }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: MainIntent) {
        when (intent) {
            MainIntent.ProfileOpened -> viewModelScope.launch { markProfileSeen() }
        }
    }
}
