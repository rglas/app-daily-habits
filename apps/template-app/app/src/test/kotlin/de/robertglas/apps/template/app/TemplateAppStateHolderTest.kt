package de.robertglas.apps.template.app

import de.robertglas.apps.template.config.TemplateAppDefaults
import de.robertglas.apps.template.data.local.InMemoryTemplateRepository
import de.robertglas.appfactory.foundation.analytics.AnalyticsEvent
import de.robertglas.appfactory.foundation.analytics.AnalyticsTracker
import de.robertglas.appfactory.foundation.preferences.InMemoryPreferencesStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TemplateAppStateHolderTest {
    @Test
    fun openSettingsUpdatesScreen() = runTest {
        val tracker = RecordingTracker()
        val scope = TestScope(StandardTestDispatcher(testScheduler))
        val repository = InMemoryTemplateRepository(InMemoryPreferencesStore())
        repository.completeOnboarding()

        val holder = TemplateAppStateHolder(
            config = TemplateAppDefaults.config,
            repository = repository,
            analyticsTracker = tracker,
            scope = scope,
        )

        holder.openSettings()

        assertEquals("template_settings_opened", tracker.events.last().name)
        assertEquals("de.robertglas.apps.template", holder.uiState.first().packageName)
    }
}

private class RecordingTracker : AnalyticsTracker {
    val events = mutableListOf<AnalyticsEvent>()

    override fun track(event: AnalyticsEvent) {
        events += event
    }
}
