package de.robertglas.apps.template

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import de.robertglas.appfactory.designsystem.components.AppScaffold
import de.robertglas.appfactory.designsystem.theme.AppFactoryTheme
import de.robertglas.appfactory.foundation.config.AppConfig

object TemplateAppDefaults {
    val config = AppConfig(
        appId = "template",
        packageName = "de.robertglas.apps.template",
        displayName = "AppFactory Template",
    )
}

@Composable
fun TemplateApp(config: AppConfig) {
    AppFactoryTheme {
        AppScaffold(title = config.displayName) { padding ->
            TemplateHomeContent(config = config, padding = padding)
        }
    }
}

@Composable
private fun TemplateHomeContent(
    config: AppConfig,
    padding: PaddingValues,
) {
    Column(modifier = Modifier.padding(padding)) {
        Text(
            text = "Baseline app template",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = config.packageName,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

