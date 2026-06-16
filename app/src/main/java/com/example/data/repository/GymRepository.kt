package com.example.data.repository

import com.example.data.db.AppDao
import com.example.data.db.ChatMessage
import com.example.data.db.Equipment
import com.example.data.db.Exercise
import com.example.data.db.WorkoutLog
import com.example.data.db.WorkoutRoutine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class GymRepository(private val appDao: AppDao) {

    val allEquipment: Flow<List<Equipment>> = appDao.getAllEquipment()
    val allRoutines: Flow<List<WorkoutRoutine>> = appDao.getAllRoutines()
    val allLogs: Flow<List<WorkoutLog>> = appDao.getAllLogs()
    val allChatMessages: Flow<List<ChatMessage>> = appDao.getAllChatMessages()

    suspend fun checkAndPrepopulate() {
        // Prepopulate Equipment if database is brand new
        if (appDao.getEquipmentCount() == 0) {
            val initialEquipment = listOf(
                Equipment(name = "Barbell with 2x 5kg plates", type = "barbell", details = "Total plates weight: 10kg. Great for squats, deadlifts, and hip thrusts.", isAvailable = true, weightKg = 10f),
                Equipment(name = "2x 5kg Dumbbells", type = "dumbbell", details = "Perfect for curls, lateral raises, and flyes.", isAvailable = true, weightKg = 10f),
                Equipment(name = "1x 10kg Dumbbell", type = "dumbbell", details = "Good for heavy single-arm rows or goblet squats.", isAvailable = true, weightKg = 10f),
                Equipment(name = "1x Resistance Band", type = "band", details = "Excellent for face pulls, lateral walks, or tricep pressdowns.", isAvailable = true, weightKg = 0f),
                Equipment(name = "Bodyweight Baseline", type = "bodyweight", details = "Always available. Push-ups, planks, air squats.", isAvailable = true, weightKg = 0f)
            )
            appDao.insertEquipmentList(initialEquipment)
        }

        // Prepopulate standard default routines if empty (so they work 100% offline!)
        if (appDao.getRoutinesCount() == 0) {
            val presetRoutines = listOf(
                WorkoutRoutine(
                    title = "Home Gym Starter Full Body",
                    description = "A versatile full body athletic program designed to wake up all key muscle chains using dumbbells and bodyweight.",
                    targetArea = "Full Body",
                    isAiGenerated = false,
                    exercisesRaw = Exercise.serializeList(listOf(
                        Exercise("Dumbbell Goblet Squat", 3, 12, "1x 10kg Dumbbell", "Hold dumbbell vertically under chin, drive knees outward, squat deep."),
                        Exercise("Dumbbell floor Chest Press", 3, 12, "2x 5kg Dumbbells", "Lie flat on back, drive elbows upward, squeeze chest."),
                        Exercise("Dumbbell Bent-Over Row", 3, 10, "2x 5kg Dumbbells / 10kg DB", "Hinge at hips, pull weights toward hip crease, keep back flat."),
                        Exercise("Banded Face Pulls", 3, 15, "Resistance Band", "Hook band to door/column. Pull handles to face, squeeze upper back."),
                        Exercise("Push-Ups", 3, 10, "Bodyweight", "Maintain rigid plank, chest to floor.")
                    ))
                ),
                WorkoutRoutine(
                    title = "Band & Dumbbell Upper Blast",
                    description = "An intense upper-body pump targeting chest, back, shoulders, and arms with resistance bands and light dumbbells.",
                    targetArea = "Upper Body",
                    isAiGenerated = false,
                    exercisesRaw = Exercise.serializeList(listOf(
                        Exercise("Dumbbell Overhead Shoulder Press", 3, 10, "2x 5kg Dumbbells", "Press upward from shoulder level. Do not arch lower back."),
                        Exercise("Banded Pull-Apart", 3, 20, "Resistance Band", "Hold band out in front, pull hands wide to touch band to chest."),
                        Exercise("Dumbbell Hammer Curl", 3, 12, "2x 5kg Dumbbells", "Neutral palms facing in. Maintain slow eccentric speed."),
                        Exercise("Banded Overhead Tricep Extension", 3, 15, "Resistance Band", "Step on one end of band, pull other end overhead, flex triceps."),
                        Exercise("Dumbbell Lateral Raise", 3, 12, "2x 5kg Dumbbells", "Slight forward lean. Lift weights out to sides to shoulder height.")
                    ))
                ),
                WorkoutRoutine(
                    title = "Barbell Heavy Lower Builder",
                    description = "A quad, glute, and hamstring builder program utilizing your barbell configuration.",
                    targetArea = "Lower Body",
                    isAiGenerated = false,
                    exercisesRaw = Exercise.serializeList(listOf(
                        Exercise("Barbell Hip Thrust", 4, 12, "Barbell + 10kg plates", "Rest upper back on sofa/bed, place barbell on hips, drive hips up."),
                        Exercise("Barbell Back Squat", 3, 10, "Barbell + 10kg plates", "Safely hoist bar onto shoulders, keep core tight, squat to parallel."),
                        Exercise("Barbell Romanian Deadlift", 3, 12, "Barbell + 10kg plates", "Hinge hips backward, keep bar close to shins, squeeze glutes to stand."),
                        Exercise("Dumbbell Walking Lunges", 3, 10, "2x 5kg Dumbbells", "Step forward and sink hips, alternate legs on each stride.")
                    ))
                )
            )
            for (routine in presetRoutines) {
                appDao.insertRoutine(routine)
            }
        }
    }

    suspend fun updateEquipment(item: Equipment) {
        appDao.updateEquipment(item)
    }

    suspend fun insertRoutine(routine: WorkoutRoutine): Long {
        return appDao.insertRoutine(routine)
    }

    suspend fun deleteRoutine(routine: WorkoutRoutine) {
        appDao.deleteRoutine(routine)
    }

    suspend fun insertLog(log: WorkoutLog) {
        appDao.insertLog(log)
    }

    suspend fun insertChatMessage(msg: ChatMessage) {
        appDao.insertChatMessage(msg)
    }

    suspend fun clearChatHistory() {
        appDao.clearChatHistory()
    }
}
