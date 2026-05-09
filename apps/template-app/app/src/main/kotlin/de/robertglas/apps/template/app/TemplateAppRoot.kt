package de.robertglas.apps.template.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.robertglas.apps.template.config.TemplateAppDefaults
import de.robertglas.apps.template.data.local.InMemoryTemplateRepository
import de.robertglas.apps.template.feature.home.HomeScreen
import de.robertglas.apps.template.feature.onboarding.OnboardingScreen
import de.robertglas.apps.template.feature.settings.SettingsScreen
import de.robertglas.apps.template.navigation.TemplateScreen
import de.robertglas.appfactory.designsystem.components.AppScaffold
import de.robertglas.appfactory.designsystem.components.AppTextButton
import de.robertglas.appfactory.designsystem.theme.AppFactoryTheme
import de.robertglas.appfactory.foundation.analytics.AnalyticsTracker
import de.robertglas.appfactory.foundation.analytics.NoOpAnalyticsTracker
import de.robertglas.appfactory.foundation.config.AppConfig
import de.robertglas.appfactory.foundation.preferences.InMemoryPreferencesStore
import de.robertglas.appfactory.foundation.preferences.PreferencesStore

@Composable
fun TemplateAppRoot(
    config: AppConfig = TemplateAppDefaults.config,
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
    DisposableEffect(stateHolder) {
        onDispose { stateHolder.close() }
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
            TemplateScreen.Home -> HomeScreen(items = state.items, onOpenSettings = onOpenSettings)
            TemplateScreen.Settings -> SettingsScreen(
                packageName = state.packageName,
                onReset = onReset,
                onOpenHome = onOpenHome,
            )
        }
    }
}
