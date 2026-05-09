package de.robertglas.appfactory.foundation.security

interface SecureValueStore {
    suspend fun putString(key: String, value: String)
    suspend fun getString(key: String): String?
    suspend fun remove(key: String)
}

class InMemorySecureValueStore : SecureValueStore {
    private val values = mutableMapOf<String, String>()

    override suspend fun putString(key: String, value: String) {
        values[key] = value
    }

    override suspend fun getString(key: String): String? = values[key]

    override suspend fun remove(key: String) {
        values.remove(key)
    }
}
