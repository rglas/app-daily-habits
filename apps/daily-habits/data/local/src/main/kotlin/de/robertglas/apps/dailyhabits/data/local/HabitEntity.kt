package de.robertglas.apps.dailyhabits.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import de.robertglas.apps.dailyhabits.domain.model.Habit

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val targetDaysPerWeek: Int,
)

fun HabitEntity.toDomain() = Habit(id = id, name = name, targetDaysPerWeek = targetDaysPerWeek)

fun Habit.toEntity() = HabitEntity(id = id, name = name, targetDaysPerWeek = targetDaysPerWeek)
