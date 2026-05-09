package de.robertglas.appfactory.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import de.robertglas.appfactory.designsystem.tokens.AppColorTokens

private val AppFactoryLightColors = lightColorScheme(
    primary = AppColorTokens.Primary,
    onPrimary = AppColorTokens.OnPrimary,
    secondary = AppColorTokens.Secondary,
    background = AppColorTokens.Background,
    surface = AppColorTokens.Surface,
    onSurface = AppColorTokens.OnSurface,
)

@Composable
fun AppFactoryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppFactoryLightColors,
        typography = MaterialTheme.typography,
        content = content,
    )
}

