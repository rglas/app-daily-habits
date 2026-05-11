package de.robertglas.apps.dailyhabits.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import de.robertglas.apps.dailyhabits.feature.onboarding.OnboardingScreen
import de.robertglas.apps.dailyhabits.feature.settings.SettingsScreen
import de.robertglas.appfactory.designsystem.theme.AppFactoryTheme

@PreviewTest
@Preview(name = "Onboarding", showBackground = true, widthDp = 360)
@Composable
fun onboardingScreenScreenshot() {
    AppFactoryTheme {
        OnboardingScreen(onGetStarted = {})
    }
}

@PreviewTest
@Preview(name = "Settings", showBackground = true, widthDp = 360)
@Composable
fun settingsScreenScreenshot() {
    AppFactoryTheme {
        SettingsScreen()
    }
}
