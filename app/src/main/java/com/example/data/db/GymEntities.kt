package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipment")
data class Equipment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "dumbbell", "barbell", "band", "bodyweight"
    val details: String, // e.g. "2x 5kg", "1x 10kg", etc.
    val isAvailable: Boolean = true,
    val weightKg: Float = 0f
)

@Entity(tableName = "workout_routines")
data class WorkoutRoutine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val targetArea: String, // "Full Body", "Upper Body", "Lower Body", "Core", "Push", "Pull"
    val exercisesRaw: String, // custom string-serialized exercises
    val isAiGenerated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_logs")
data class WorkoutLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routineTitle: String,
    val durationMinutes: Int,
    val exercisesCount: Int,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user" or "trainer"
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class Exercise(
    val name: String,
    val sets: Int,
    val reps: Int,
    val weight: String,
    val notes: String
) {
    companion object {
        fun serializeList(list: List<Exercise>): String {
            return list.joinToString(";;") { "${it.name}||${it.sets}||${it.reps}||${it.weight}||${it.notes}" }
        }

        fun deserializeList(str: String): List<Exercise> {
            if (str.isBlank()) return emptyList()
            return str.split(";;").mapNotNull {
                val parts = it.split("||")
                if (parts.size >= 5) {
                    Exercise(
                        name = parts[0],
                        sets = parts[1].toIntOrNull() ?: 3,
                        reps = parts[2].toIntOrNull() ?: 12,
                        weight = parts[3],
                        notes = parts[4]
                    )
                } else null
            }
        }
    }
}
