package de.robertglas.apps.dailyhabits.data.repository

import de.robertglas.apps.dailyhabits.domain.model.Habit
import de.robertglas.apps.dailyhabits.domain.model.HabitCompletion
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface HabitRepository {
    fun getHabits(): Flow<List<Habit>>
    fun getCompletionsForDate(date: LocalDate): Flow<List<HabitCompletion>>
    suspend fun insertHabit(habit: Habit)
    suspend fun toggleCompletion(habitId: String, date: LocalDate)
}
