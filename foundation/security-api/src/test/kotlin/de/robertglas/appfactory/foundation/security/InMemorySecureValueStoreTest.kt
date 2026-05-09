package de.robertglas.appfactory.foundation.security

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemorySecureValueStoreTest {
    @Test
    fun storesAndRemovesValues() = runTest {
        val store = InMemorySecureValueStore()

        store.putString("token", "secret")
        assertEquals("secret", store.getString("token"))

        store.remove("token")
        assertNull(store.getString("token"))
    }
}
