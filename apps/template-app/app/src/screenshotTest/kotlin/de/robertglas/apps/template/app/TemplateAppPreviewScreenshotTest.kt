package de.robertglas.apps.template.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import de.robertglas.apps.template.domain.model.TemplateItem
import de.robertglas.apps.template.domain.model.TemplateItemId
import de.robertglas.apps.template.feature.home.HomeScreen
import de.robertglas.apps.template.feature.onboarding.OnboardingScreen
import de.robertglas.apps.template.feature.settings.SettingsScreen
import de.robertglas.appfactory.designsystem.theme.AppFactoryTheme

@PreviewTest
@Preview(name = "Onboarding", showBackground = true, widthDp = 360)
@Composable
fun onboardingScreenScreenshot() {
    ThemedPreview {
        OnboardingScreen(onComplete = {})
    }
}

@PreviewTest
@Preview(name = "Home with items", showBackground = true, widthDp = 360)
@Composable
fun homeScreenScreenshot() {
    ThemedPreview {
        HomeScreen(
            items = listOf(
                TemplateItem(
                    id = TemplateItemId("welcome"),
                    title = "Welcome",
                    description = "Template apps start from shared platform modules.",
                ),
            ),
            onOpenSettings = {},
        )
    }
}

@PreviewTest
@Preview(name = "Settings", showBackground = true, widthDp = 360)
@Composable
fun settingsScreenScreenshot() {
    ThemedPreview {
        SettingsScreen(
            packageName = "de.robertglas.apps.template",
            onReset = {},
            onOpenHome = {},
        )
    }
}

@PreviewTest
@Preview(name = "App root", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun appRootScreenshot() {
    TemplateAppRoot()
}

@Composable
private fun ThemedPreview(content: @Composable () -> Unit) {
    AppFactoryTheme(content = content)
}
