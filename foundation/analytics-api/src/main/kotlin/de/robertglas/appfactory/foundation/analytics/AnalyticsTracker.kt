package de.robertglas.appfactory.foundation.analytics

data class AnalyticsEvent(
    val name: String,
    val parameters: Map<String, String> = emptyMap(),
)

interface AnalyticsTracker {
    fun track(event: AnalyticsEvent)
}

object NoOpAnalyticsTracker : AnalyticsTracker {
    override fun track(event: AnalyticsEvent) = Unit
}
