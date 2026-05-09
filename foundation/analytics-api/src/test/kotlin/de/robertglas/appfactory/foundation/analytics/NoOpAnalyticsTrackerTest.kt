package de.robertglas.appfactory.foundation.analytics

import org.junit.Test

class NoOpAnalyticsTrackerTest {
    @Test
    fun trackDoesNotThrow() {
        NoOpAnalyticsTracker.track(AnalyticsEvent("template_opened"))
    }
}
