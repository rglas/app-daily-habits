package de.robertglas.apps.dailyhabits.data.local

import de.robertglas.apps.dailyhabits.data.repository.HabitRepository
import de.robertglas.apps.dailyhabits.domain.model.Habit
import de.robertglas.apps.dailyhabits.domain.model.HabitCompletion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class RoomHabitRepository @Inject constructor(
    private val dao: HabitDao,
) : HabitRepository {

    override fun getHabits(): Flow<List<Habit>> =
        dao.getHabits().map { list -> list.map { it.toDomain() } }

    override fun getCompletionsForDate(date: LocalDate): Flow<List<HabitCompletion>> =
        dao.getCompletionsForDate(date.toString()).map { list -> list.map { it.toDomain() } }

    override suspend fun insertHabit(habit: Habit) = dao.insertHabit(habit.toEntity())

    override suspend fun toggleCompletion(habitId: String, date: LocalDate) {
        if (dao.completionCount(habitId, date.toString()) > 0) {
            dao.deleteCompletion(habitId, date.toString())
        } else {
            dao.insertCompletion(HabitCompletionEntity(habitId, date.toString()))
        }
    }
}
