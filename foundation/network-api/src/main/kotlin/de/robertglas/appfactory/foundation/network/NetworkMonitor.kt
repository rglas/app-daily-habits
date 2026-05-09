package de.robertglas.appfactory.foundation.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface NetworkMonitor {
    val isOnline: StateFlow<Boolean>
}

class MutableNetworkMonitor(
    initialOnline: Boolean = true,
) : NetworkMonitor {
    private val onlineState = MutableStateFlow(initialOnline)

    override val isOnline: StateFlow<Boolean> = onlineState.asStateFlow()

    fun setOnline(isOnline: Boolean) {
        onlineState.value = isOnline
    }
}
