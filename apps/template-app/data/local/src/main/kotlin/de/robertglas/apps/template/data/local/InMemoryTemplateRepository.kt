package de.robertglas.apps.template.data.local

import de.robertglas.apps.template.data.repository.TemplateRepository
import de.robertglas.apps.template.domain.model.TemplateItem
import de.robertglas.apps.template.domain.model.TemplateItemId
import de.robertglas.appfactory.foundation.preferences.PreferencesStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class InMemoryTemplateRepository(
    private val preferencesStore: PreferencesStore,
) : TemplateRepository {
    private val demoItems = MutableStateFlow(defaultTemplateItems())

    override val items: StateFlow<List<TemplateItem>> = demoItems
    override val onboardingCompleted: Flow<Boolean> =
        preferencesStore.observeBoolean(ONBOARDING_COMPLETED_KEY)

    override suspend fun completeOnboarding() {
        preferencesStore.putBoolean(ONBOARDING_COMPLETED_KEY, true)
    }

    override suspend fun resetDemoData() {
        demoItems.value = defaultTemplateItems()
        preferencesStore.clear()
    }

    private companion object {
        const val ONBOARDING_COMPLETED_KEY = "template_onboarding_completed"
    }
}

fun defaultTemplateItems(): List<TemplateItem> =
    listOf(
        TemplateItem(
            id = TemplateItemId("foundation"),
            title = "Foundation first",
            description = "Shared config, analytics, preferences, and result types stay outside app UI.",
        ),
        TemplateItem(
            id = TemplateItemId("design-system"),
            title = "Design-system UI",
            description = "Screens compose shared cards, buttons, state messages, and settings rows.",
        ),
        TemplateItem(
            id = TemplateItemId("privacy"),
            title = "Privacy by default",
            description = "The default analytics tracker is no-op and real providers require app consent wiring.",
        ),
    )
