package de.robertglas.apps.dailyhabits.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.robertglas.apps.dailyhabits.domain.model.Habit
import de.robertglas.apps.dailyhabits.domain.usecase.AddHabitUseCase
import de.robertglas.apps.dailyhabits.domain.usecase.GetHabitsWithTodayStatusUseCase
import de.robertglas.apps.dailyhabits.domain.usecase.ToggleHabitCompletionUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getHabitsWithTodayStatus: GetHabitsWithTodayStatusUseCase,
    private val toggleHabitCompletion: ToggleHabitCompletionUseCase,
    private val addHabit: AddHabitUseCase,
) : ViewModel() {

    val habitsWithStatus = getHabitsWithTodayStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleCompletion(habitId: String) {
        viewModelScope.launch { toggleHabitCompletion(habitId) }
    }

    fun addHabit(name: String, targetDaysPerWeek: Int) {
        viewModelScope.launch { addHabit.invoke(name, targetDaysPerWeek) }
    }
}
