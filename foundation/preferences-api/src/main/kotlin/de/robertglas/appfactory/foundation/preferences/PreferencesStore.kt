package de.robertglas.appfactory.foundation.preferences

import kotlinx.coroutines.flow.Flow

interface PreferencesStore {
    fun observeBoolean(key: String, defaultValue: Boolean = false): Flow<Boolean>
    suspend fun putBoolean(key: String, value: Boolean)
    suspend fun clear()
}
