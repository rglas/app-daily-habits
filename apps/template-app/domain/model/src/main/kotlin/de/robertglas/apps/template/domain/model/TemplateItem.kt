package de.robertglas.apps.template.domain.model

data class TemplateItem(
    val id: TemplateItemId,
    val title: String,
    val description: String,
)

@JvmInline
value class TemplateItemId(val value: String)
