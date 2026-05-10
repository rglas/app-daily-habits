package de.robertglas.appfactory.foundation.datastore

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

interface KeyValueDataStore {
    fun observeBoolean(key: String, defaultValue: Boolean = false): Flow<Boolean>
    fun observeString(key: String, defaultValue: String = ""): Flow<String>
    suspend fun putBoolean(key: String, value: Boolean)
    suspend fun putString(key: String, value: String)
    suspend fun remove(key: String)
    suspend fun clear()
}

class InMemoryKeyValueDataStore : KeyValueDataStore {
    private val values = MutableStateFlow<Map<String, Any>>(emptyMap())

    override fun observeBoolean(key: String, defaultValue: Boolean): Flow<Boolean> {
        return values
            .map { (it[key] as? Boolean) ?: defaultValue }
            .distinctUntilChanged()
    }

    override fun observeString(key: String, defaultValue: String): Flow<String> {
        return values
            .map { (it[key] as? String) ?: defaultValue }
            .distinctUntilChanged()
    }

    override suspend fun putBoolean(key: String, value: Boolean) {
        values.update { current -> current + (key to value) }
    }

    override suspend fun putString(key: String, value: String) {
        values.update { current -> current + (key to value) }
    }

    override suspend fun remove(key: String) {
        values.update { current -> current - key }
    }

    override suspend fun clear() {
        values.value = emptyMap()
    }
}
