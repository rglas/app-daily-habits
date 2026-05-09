package de.robertglas.appfactory.foundation.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryPreferencesStoreTest {
    @Test
    fun storesAndClearsBooleanValues() = runTest {
        val store = InMemoryPreferencesStore()

        assertFalse(store.observeBoolean("onboarding").first())

        store.putBoolean("onboarding", true)

        assertTrue(store.observeBoolean("onboarding").first())

        store.clear()

        assertFalse(store.observeBoolean("onboarding").first())
    }
}
