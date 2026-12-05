package com.flatrock.famousquotequiz.domain.event

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

interface AppEventBus {
    val events: Flow<AppEvent>
    suspend fun publish(event: AppEvent)
}

@Singleton
class DefaultAppEventBus @Inject constructor() : AppEventBus {

    private val _events = MutableSharedFlow<AppEvent>(extraBufferCapacity = 16)

    override val events: Flow<AppEvent> = _events.asSharedFlow()

    override suspend fun publish(event: AppEvent) {
        _events.emit(event)
    }
}
