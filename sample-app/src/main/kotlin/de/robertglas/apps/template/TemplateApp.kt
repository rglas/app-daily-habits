package de.robertglas.apps.template

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.robertglas.appfactory.designsystem.components.AppButton
import de.robertglas.appfactory.designsystem.components.AppCard
import de.robertglas.appfactory.designsystem.components.AppEmptyState
import de.robertglas.appfactory.designsystem.components.AppScaffold
import de.robertglas.appfactory.designsystem.components.AppSettingsRow
import de.robertglas.appfactory.designsystem.components.AppTextButton
import de.robertglas.appfactory.designsystem.theme.AppFactoryTheme
import de.robertglas.appfactory.foundation.analytics.AnalyticsEvent
import de.robertglas.appfactory.foundation.analytics.AnalyticsTracker
import de.robertglas.appfactory.foundation.analytics.NoOpAnalyticsTracker
import de.robertglas.appfactory.foundation.config.AppConfig
import de.robertglas.appfactory.foundation.preferences.InMemoryPreferencesStore
import de.robertglas.appfactory.foundation.preferences.PreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

object TemplateAppDefaults {
    val config = AppConfig(
        appId = "template",
        packageName = "de.robertglas.apps.template",
        displayName = "AppFactory Template",
    )
}

@Composable
fun TemplateApp(
    config: AppConfig,
    analyticsTracker: AnalyticsTracker = NoOpAnalyticsTracker,
    preferencesStore: PreferencesStore = remember { InMemoryPreferencesStore() },
) {
    val stateHolder = remember(config, analyticsTracker, preferencesStore) {
        TemplateAppStateHolder(
            config = config,
            repository = InMemoryTemplateRepository(preferencesStore),
            analyticsTracker = analyticsTracker,
        )
    }
    val state by stateHolder.uiState.collectAsState()

    LaunchedEffect(stateHolder) {
        stateHolder.trackAppOpened()
    }

    AppFactoryTheme {
        AppScaffold(
            title = config.displayName,
            actions = {
                AppTextButton(
                    text = if (state.screen == TemplateScreen.Settings) "Home" else "Settings",
                    onClick = {
                        if (state.screen == TemplateScreen.Settings) {
                            stateHolder.openHome()
                        } else {
                            stateHolder.openSettings()
                        }
                    },
                )
            },
        ) { padding ->
            TemplateContent(
                state = state,
                padding = padding,
                onCompleteOnboarding = stateHolder::completeOnboarding,
                onOpenHome = stateHolder::openHome,
                onOpenSettings = stateHolder::openSettings,
                onReset = stateHolder::resetDemoData,
            )
        }
    }
}

@Composable
private fun TemplateContent(
    state: TemplateUiState,
    padding: PaddingValues,
    onCompleteOnboarding: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onReset: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        when (state.screen) {
            TemplateScreen.Onboarding -> OnboardingScreen(onComplete = onCompleteOnboarding)
            TemplateScreen.Home -> HomeScreen(state = state, onOpenSettings = onOpenSettings)
            TemplateScreen.Settings -> SettingsScreen(state = state, onReset = onReset, onOpenHome = onOpenHome)
        }
    }
}

@Composable
private fun OnboardingScreen(onComplete: () -> Unit) {
    AppCard {
        androidx.compose.material3.Text(text = "Welcome")
        androidx.compose.material3.Text(
            text = "This template demonstrates state, fake data, privacy controls, and design-system usage.",
        )
        AppButton(
            text = "Start",
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun HomeScreen(
    state: TemplateUiState,
    onOpenSettings: () -> Unit,
) {
    if (state.items.isEmpty()) {
        AppEmptyState(
            title = "No demo items",
            message = "Reset demo data from Settings to reload the local sample content.",
        )
    } else {
        state.items.forEach { item ->
            AppCard {
                androidx.compose.material3.Text(text = item.title)
                androidx.compose.material3.Text(text = item.description)
            }
        }
    }
    AppButton(
        text = "Privacy settings",
        onClick = onOpenSettings,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun SettingsScreen(
    state: TemplateUiState,
    onReset: () -> Unit,
    onOpenHome: () -> Unit,
) {
    AppSettingsRow(
        title = "Privacy",
        supportingText = "Analytics defaults to a no-op tracker until an app enables a provider with consent.",
    )
    AppSettingsRow(
        title = "Package",
        supportingText = state.packageName,
    )
    AppSettingsRow(
        title = "Premium",
        supportingText = "Placeholder only. Access must be enforced by domain logic before real billing ships.",
    )
    AppButton(
        text = "Reset demo data",
        onClick = onReset,
        modifier = Modifier.fillMaxWidth(),
    )
    AppTextButton(
        text = "Back to home",
        onClick = onOpenHome,
        modifier = Modifier.fillMaxWidth(),
    )
}

data class TemplateItem(
    val id: TemplateItemId,
    val title: String,
    val description: String,
)

@JvmInline
value class TemplateItemId(val value: String)

interface TemplateRepository {
    val items: StateFlow<List<TemplateItem>>
    val onboardingCompleted: Flow<Boolean>
    suspend fun completeOnboarding()
    suspend fun resetDemoData()
}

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

    fun close() {
        // Kept for tests and future real stores that may own resources.
    }

    private companion object {
        const val ONBOARDING_COMPLETED_KEY = "template_onboarding_completed"
    }
}

class GetTemplateItemsUseCase(
    private val repository: TemplateRepository,
) {
    operator fun invoke(): StateFlow<List<TemplateItem>> = repository.items
}

class CompleteOnboardingUseCase(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke() = repository.completeOnboarding()
}

class ResetDemoDataUseCase(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke() = repository.resetDemoData()
}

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
}

data class TemplateUiState(
    val screen: TemplateScreen = TemplateScreen.Onboarding,
    val items: List<TemplateItem> = emptyList(),
    val packageName: String = "",
)

enum class TemplateScreen {
    Onboarding,
    Home,
    Settings,
}

private fun defaultTemplateItems(): List<TemplateItem> =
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
