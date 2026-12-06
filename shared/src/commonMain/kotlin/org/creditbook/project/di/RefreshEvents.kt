package org.creditbook.project.di

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

object RefreshEvents {
    private val _connectivityRestored = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val connectivityRestored: SharedFlow<Unit> = _connectivityRestored

    suspend fun emitConnectivityRestored() {
        _connectivityRestored.emit(Unit)
    }
}