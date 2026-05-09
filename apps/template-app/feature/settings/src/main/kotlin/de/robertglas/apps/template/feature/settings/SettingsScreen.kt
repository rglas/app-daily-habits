package de.robertglas.apps.template.feature.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import de.robertglas.appfactory.designsystem.components.AppButton
import de.robertglas.appfactory.designsystem.components.AppSettingsRow
import de.robertglas.appfactory.designsystem.components.AppTextButton

@Composable
fun SettingsScreen(
    packageName: String,
    onReset: () -> Unit,
    onOpenHome: () -> Unit,
) {
    AppSettingsRow(
        title = "Privacy",
        supportingText = "Analytics defaults to a no-op tracker until an app enables a provider with consent.",
    )
    AppSettingsRow(
        title = "Package",
        supportingText = packageName,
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
