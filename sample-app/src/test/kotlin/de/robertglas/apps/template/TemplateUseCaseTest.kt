package de.robertglas.apps.template

import de.robertglas.appfactory.foundation.preferences.InMemoryPreferencesStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateUseCaseTest {
    @Test
    fun getItemsReturnsDemoContent() = runTest {
        val repository = InMemoryTemplateRepository(InMemoryPreferencesStore())
        val getItems = GetTemplateItemsUseCase(repository)

        assertEquals(3, getItems().first().size)

        repository.close()
    }

    @Test
    fun completeOnboardingUpdatesRepository() = runTest {
        val repository = InMemoryTemplateRepository(InMemoryPreferencesStore())
        val completeOnboarding = CompleteOnboardingUseCase(repository)

        completeOnboarding()

        assertTrue(repository.onboardingCompleted.first())

        repository.close()
    }
}
