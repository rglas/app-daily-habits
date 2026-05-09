package de.robertglas.apps.template.app

import de.robertglas.apps.template.data.repository.TemplateRepository
import de.robertglas.apps.template.domain.model.TemplateItem
import de.robertglas.apps.template.domain.usecase.CompleteOnboardingUseCase
import de.robertglas.apps.template.domain.usecase.GetTemplateItemsUseCase
import de.robertglas.apps.template.domain.usecase.ResetDemoDataUseCase
import de.robertglas.apps.template.navigation.TemplateScreen
import de.robertglas.appfactory.foundation.analytics.AnalyticsEvent
import de.robertglas.appfactory.foundation.analytics.AnalyticsTracker
import de.robertglas.appfactory.foundation.config.AppConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TemplateAppStateHolder(
    config: AppConfig,
    repository: TemplateRepository,
    private val analyticsTracker: AnalyticsTracker,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val getItems = GetTemplateItemsUseCase(repository)
    private val completeOnboarding = CompleteOnboardingUseCase(repository)
    private val resetDemoData = ResetDemoDataUseCase(repository)
    private val currentScreen = MutableStateFlow(TemplateScreen.Home)

    val uiState: StateFlow<TemplateUiState> =
        combine(repository.onboardingCompleted, getItems(), currentScreen) { onboardingCompleted, items, screen ->
            TemplateUiState(
                screen = if (!onboardingCompleted) TemplateScreen.Onboarding else screen,
                items = items,
                packageName = config.packageName,
            )
        }.stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = TemplateUiState(packageName = config.packageName),
        )

    fun trackAppOpened() {
        analyticsTracker.track(AnalyticsEvent("template_app_opened"))
    }

    fun completeOnboarding() {
        scope.launch {
            completeOnboarding.invoke()
            currentScreen.value = TemplateScreen.Home
            analyticsTracker.track(AnalyticsEvent("template_onboarding_completed"))
        }
    }

    fun openHome() {
        currentScreen.value = TemplateScreen.Home
    }

    fun openSettings() {
        currentScreen.value = TemplateScreen.Settings
        analyticsTracker.track(AnalyticsEvent("template_settings_opened"))
    }

    fun resetDemoData() {
        scope.launch {
            resetDemoData.invoke()
            currentScreen.value = TemplateScreen.Onboarding
        }
    }

    fun close() {
        scope.cancel()
    }
}

data class TemplateUiState(
    val screen: TemplateScreen = TemplateScreen.Onboarding,
    val items: List<TemplateItem> = emptyList(),
    val packageName: String = "",
)
