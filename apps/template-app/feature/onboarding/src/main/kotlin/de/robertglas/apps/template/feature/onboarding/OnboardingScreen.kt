package de.robertglas.apps.template.feature.onboarding

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import de.robertglas.appfactory.designsystem.components.AppButton
import de.robertglas.appfactory.designsystem.components.AppCard

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    AppCard {
        Text(text = "Welcome")
        Text(text = "This template demonstrates state, fake data, privacy controls, and design-system usage.")
        AppButton(
            text = "Start",
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
