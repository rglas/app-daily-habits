package de.robertglas.apps.template.feature.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import de.robertglas.apps.template.domain.model.TemplateItem
import de.robertglas.appfactory.designsystem.components.AppButton
import de.robertglas.appfactory.designsystem.components.AppCard
import de.robertglas.appfactory.designsystem.components.AppEmptyState

@Composable
fun HomeScreen(
    items: List<TemplateItem>,
    onOpenSettings: () -> Unit,
) {
    if (items.isEmpty()) {
        AppEmptyState(
            title = "No demo items",
            message = "Reset demo data from Settings to reload the local sample content.",
        )
    } else {
        items.forEach { item ->
            AppCard {
                Text(text = item.title)
                Text(text = item.description)
            }
        }
    }
    AppButton(
        text = "Privacy settings",
        onClick = onOpenSettings,
        modifier = Modifier.fillMaxWidth(),
    )
}
