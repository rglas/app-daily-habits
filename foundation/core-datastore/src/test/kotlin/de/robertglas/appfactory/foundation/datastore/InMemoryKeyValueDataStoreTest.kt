package de.robertglas.appfactory.foundation.datastore

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryKeyValueDataStoreTest {
    @Test
    fun storesAndReadsBooleanValues() = runTest {
        val store = InMemoryKeyValueDataStore()

        assertFalse(store.observeBoolean("premium").first())
        store.putBoolean("premium", true)
        assertTrue(store.observeBoolean("premium").first())
    }

    @Test
    fun storesAndReadsStringValues() = runTest {
        val store = InMemoryKeyValueDataStore()

        assertEquals("", store.observeString("user").first())
        store.putString("user", "alice")
        assertEquals("alice", store.observeString("user").first())
    }

    @Test
    fun removeAndClearResetValuesToDefaults() = runTest {
        val store = InMemoryKeyValueDataStore()
        store.putBoolean("premium", true)
        store.putString("user", "alice")

        store.remove("premium")
        assertFalse(store.observeBoolean("premium").first())

        store.clear()
        assertEquals("", store.observeString("user").first())
    }
}
