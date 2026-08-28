package com.swordfish.lemuroid.app.shared.cheevos

import com.swordfish.lemuroid.lib.injection.PerApp
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

@PerApp
class CheevosNotificationManager @Inject constructor() {
    private val _events = MutableSharedFlow<CignuroidCheevosEvent>(extraBufferCapacity = 10)
    val events = _events.asSharedFlow()

    fun postEvent(event: CignuroidCheevosEvent) {
        _events.tryEmit(event)
    }
}
