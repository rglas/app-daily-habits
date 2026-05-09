package de.robertglas.apps.template

import de.robertglas.appfactory.foundation.preferences.InMemoryPreferencesStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateRepositoryTest {
    @Test
    fun completeOnboardingStoresState() = runTest {
        val repository = InMemoryTemplateRepository(InMemoryPreferencesStore())

        assertFalse(repository.onboardingCompleted.first())

        repository.completeOnboarding()

        assertTrue(repository.onboardingCompleted.first())

        repository.close()
    }
}
