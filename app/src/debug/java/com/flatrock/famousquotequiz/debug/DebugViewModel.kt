package com.flatrock.famousquotequiz.debug

import androidx.lifecycle.ViewModel
import com.flatrock.famousquotequiz.mockserver.NetworkSimulator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class DebugViewModel @Inject constructor(
    private val networkSimulator: NetworkSimulator,
) : ViewModel() {

    private val _offline = MutableStateFlow(networkSimulator.isOffline)
    val offline: StateFlow<Boolean> = _offline.asStateFlow()

    fun setOffline(offline: Boolean) {
        networkSimulator.isOffline = offline
        _offline.value = offline
    }
}
