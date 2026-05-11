package de.robertglas.apps.dailyhabits.domain.usecase

import de.robertglas.apps.dailyhabits.data.repository.HabitRepository
import de.robertglas.apps.dailyhabits.domain.model.Habit
import de.robertglas.apps.dailyhabits.domain.model.HabitCompletion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HabitUseCasesTest {

    private val habit = Habit(id = "1", name = "Exercise", targetDaysPerWeek = 5)
    private val today = LocalDate.now()

    @Test
    fun getHabitsWithTodayStatusReturnsFalseWhenNoCompletion() = runTest {
        val repo = FakeHabitRepository(habits = listOf(habit), completions = emptyList())
        val useCase = GetHabitsWithTodayStatusUseCase(repo)

        val result = useCase().first()

        assertEquals(1, result.size)
        assertFalse(result.first().second)
    }

    @Test
    fun getHabitsWithTodayStatusReturnsTrueWhenCompleted() = runTest {
        val completion = HabitCompletion(habitId = "1", date = today)
        val repo = FakeHabitRepository(habits = listOf(habit), completions = listOf(completion))
        val useCase = GetHabitsWithTodayStatusUseCase(repo)

        val result = useCase().first()

        assertTrue(result.first().second)
    }

    @Test
    fun addHabitInsertsWithGeneratedId() = runTest {
        val repo = FakeHabitRepository()
        val useCase = AddHabitUseCase(repo)

        useCase("Morning run", 5)

        assertEquals(1, repo.insertedHabits.size)
        assertEquals("Morning run", repo.insertedHabits.first().name)
        assertEquals(5, repo.insertedHabits.first().targetDaysPerWeek)
    }
}

private class FakeHabitRepository(
    habits: List<Habit> = emptyList(),
    completions: List<HabitCompletion> = emptyList(),
) : HabitRepository {
    val insertedHabits = mutableListOf<Habit>()
    private val habitsFlow = MutableStateFlow(habits)
    private val completionsFlow = MutableStateFlow(completions)

    override fun getHabits(): Flow<List<Habit>> = habitsFlow

    override fun getCompletionsForDate(date: LocalDate): Flow<List<HabitCompletion>> =
        MutableStateFlow(completionsFlow.value.filter { it.date == date })

    override suspend fun insertHabit(habit: Habit) {
        insertedHabits += habit
    }

    override suspend fun toggleCompletion(habitId: String, date: LocalDate) {}
}
