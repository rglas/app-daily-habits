package de.robertglas.apps.dailyhabits.domain.usecase

import de.robertglas.apps.dailyhabits.data.repository.HabitRepository
import de.robertglas.apps.dailyhabits.domain.model.Habit
import java.util.UUID
import javax.inject.Inject

class AddHabitUseCase @Inject constructor(
    private val repository: HabitRepository,
) {
    suspend operator fun invoke(name: String, targetDaysPerWeek: Int) {
        repository.insertHabit(
            Habit(
                id = UUID.randomUUID().toString(),
                name = name,
                targetDaysPerWeek = targetDaysPerWeek,
            ),
        )
    }
}
