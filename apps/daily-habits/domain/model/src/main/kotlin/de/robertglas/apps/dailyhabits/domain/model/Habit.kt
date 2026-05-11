package de.robertglas.apps.dailyhabits.domain.model

data class Habit(
    val id: String,
    val name: String,
    val targetDaysPerWeek: Int,
)
