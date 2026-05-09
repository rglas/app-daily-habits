package de.robertglas.apps.template.data.repository

import de.robertglas.apps.template.domain.model.TemplateItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface TemplateRepository {
    val items: StateFlow<List<TemplateItem>>
    val onboardingCompleted: Flow<Boolean>
    suspend fun completeOnboarding()
    suspend fun resetDemoData()
}
