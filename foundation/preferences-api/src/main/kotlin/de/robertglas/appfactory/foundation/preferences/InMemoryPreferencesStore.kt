package de.robertglas.appfactory.foundation.preferences

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class InMemoryPreferencesStore : PreferencesStore {
    private val values = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    override fun observeBoolean(key: String, defaultValue: Boolean): Flow<Boolean> =
        values.map { current -> current[key] ?: defaultValue }

    override suspend fun putBoolean(key: String, value: Boolean) {
        values.value = values.value + (key to value)
    }

    override suspend fun clear() {
        values.value = emptyMap()
    }
}
