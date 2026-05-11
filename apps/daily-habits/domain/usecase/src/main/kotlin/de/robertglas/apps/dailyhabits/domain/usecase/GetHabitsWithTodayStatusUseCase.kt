package de.robertglas.apps.dailyhabits.domain.usecase

import de.robertglas.apps.dailyhabits.data.repository.HabitRepository
import de.robertglas.apps.dailyhabits.domain.model.Habit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject

class GetHabitsWithTodayStatusUseCase @Inject constructor(
    private val repository: HabitRepository,
) {
    operator fun invoke(): Flow<List<Pair<Habit, Boolean>>> {
        val today = LocalDate.now()
        return combine(
            repository.getHabits(),
            repository.getCompletionsForDate(today),
        ) { habits, completions ->
            val completedIds = completions.map { it.habitId }.toSet()
            habits.map { habit -> habit to (habit.id in completedIds) }
        }
    }
}
