package de.robertglas.apps.dailyhabits.domain.usecase

import de.robertglas.apps.dailyhabits.data.repository.HabitRepository
import java.time.LocalDate
import javax.inject.Inject

class ToggleHabitCompletionUseCase @Inject constructor(
    private val repository: HabitRepository,
) {
    suspend operator fun invoke(habitId: String) {
        repository.toggleCompletion(habitId, LocalDate.now())
    }
}
