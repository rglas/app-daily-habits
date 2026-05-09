package de.robertglas.apps.template.domain.usecase

import de.robertglas.apps.template.data.repository.TemplateRepository
import de.robertglas.apps.template.domain.model.TemplateItem
import kotlinx.coroutines.flow.StateFlow

class GetTemplateItemsUseCase(
    private val repository: TemplateRepository,
) {
    operator fun invoke(): StateFlow<List<TemplateItem>> = repository.items
}

class CompleteOnboardingUseCase(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke() = repository.completeOnboarding()
}

class ResetDemoDataUseCase(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke() = repository.resetDemoData()
}
