package de.robertglas.appfactory.foundation.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NavigationEntry(
    val route: String,
    val arguments: Map<String, String> = emptyMap(),
)

interface NavigationStack {
    val backstack: StateFlow<List<NavigationEntry>>
    val current: NavigationEntry?

    fun push(entry: NavigationEntry)
    fun pop(): Boolean
    fun replaceRoot(entry: NavigationEntry)
    fun clearAndPush(entry: NavigationEntry)
}

class MutableNavigationStack(start: NavigationEntry) : NavigationStack {
    private val state = MutableStateFlow(listOf(start))

    override val backstack: StateFlow<List<NavigationEntry>> = state.asStateFlow()

    override val current: NavigationEntry?
        get() = state.value.lastOrNull()

    override fun push(entry: NavigationEntry) {
        state.update { it + entry }
    }

    override fun pop(): Boolean {
        if (state.value.size <= 1) {
            return false
        }
        state.update { currentStack -> currentStack.dropLast(1) }
        return true
    }

    override fun replaceRoot(entry: NavigationEntry) {
        state.value = listOf(entry)
    }

    override fun clearAndPush(entry: NavigationEntry) {
        state.value = listOf(entry)
    }
}
