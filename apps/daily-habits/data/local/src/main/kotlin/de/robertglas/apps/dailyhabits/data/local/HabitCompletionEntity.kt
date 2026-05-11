package de.robertglas.apps.dailyhabits.data.local

import androidx.room.Entity
import de.robertglas.apps.dailyhabits.domain.model.HabitCompletion
import java.time.LocalDate

@Entity(tableName = "habit_completions", primaryKeys = ["habitId", "date"])
data class HabitCompletionEntity(
    val habitId: String,
    val date: String,
)

fun HabitCompletionEntity.toDomain() = HabitCompletion(
    habitId = habitId,
    date = LocalDate.parse(date),
)

fun HabitCompletion.toEntity() = HabitCompletionEntity(
    habitId = habitId,
    date = date.toString(),
)
