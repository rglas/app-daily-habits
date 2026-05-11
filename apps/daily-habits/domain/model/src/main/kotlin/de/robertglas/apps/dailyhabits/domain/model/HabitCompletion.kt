package de.robertglas.apps.dailyhabits.domain.model

import java.time.LocalDate

data class HabitCompletion(
    val habitId: String,
    val date: LocalDate,
)
