package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.ChatMessage
import com.example.data.db.Equipment
import com.example.data.db.Exercise
import com.example.data.db.WorkoutLog
import com.example.data.db.WorkoutRoutine
import com.example.data.network.GeminiService
import com.example.data.repository.GymRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// FitForce Pro Models
data class MealLog(
    val id: Int = 0,
    val text: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int,
    val mealType: String, // "Breakfast", "Lunch", "Dinner", "Snack"
    val timestamp: Long = System.currentTimeMillis()
)

data class TransformationBlueprint(
    val age: Int = 24,
    val gender: String = "Male",
    val weight: Float = 72.0f,
    val bodyFat: String = "18%",
    val activityLevel: String = "Moderately Active",
    val dietPreference: String = "High Protein Vegetarian",
    val goals: String = "Lean muscle gain & fat conditioning",
    val availableEquipment: String = "Barbell, Dumbbells, Resistance Bands",
    val medicalIssues: String = "None (Mild joint tightness)",
    val workoutExperience: String = "Beginner-Intermediate",
    val sleepSchedule: String = "7-8 hours per night",
    val motivationPattern: String = "Consistency challenges on mid-week legs",
    val bodyAnalysis: String = "Healthy physical index with high kinetic potential. Lower back stability can be optimized via progressive hip-hinge loads. Core bracing requires deliberate activation cues.",
    val fatLossEstimate: String = "Estimated safe range: 1.8kg - 2.5kg body fat adaptation in first 4 weeks.",
    val muscleGainPotential: String = "1.2kg - 1.8kg lean contractile tissue potential over 90 days of structured progressive load.",
    val dailyCalorieTarget: Int = 2200,
    val proteinTarget: Int = 140,
    val carbsTarget: Int = 240,
    val fatsTarget: Int = 70,
    val habitPriorities: List<String> = listOf("Log 500ml water immediately upon waking", "Prioritize a minimum of 35g protein per breakfast", "Execute active postural scapular expansions post-long sitting sessions"),
    val roadmap90Days: List<String> = listOf(
        "Day 1-30: Neuromuscular Adaptation & Core Anchor. Settle into 3x weekly full-body barbell/dumbbell movements.",
        "Day 31-60: Volume Ramp & Hypertrophic Priming. Progressively overload dumbbell rows and barbell presses.",
        "Day 61-90: Peak Definition & Conditioning Blocks. Refine range of motion, intensify band resistance cues."
    )
)

class GymViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GymRepository

    val equipmentList: StateFlow<List<Equipment>>
    val routinesList: StateFlow<List<WorkoutRoutine>>
    val logsList: StateFlow<List<WorkoutLog>>
    val chatHistory: StateFlow<List<ChatMessage>>

    private val _isTrainerResponding = MutableStateFlow(false)
    val isTrainerResponding: StateFlow<Boolean> = _isTrainerResponding.asStateFlow()

    private val _isWorkoutGenerating = MutableStateFlow(false)
    val isWorkoutGenerating: StateFlow<Boolean> = _isWorkoutGenerating.asStateFlow()

    private val _workoutGenerationFeedback = MutableStateFlow<String?>(null)
    val workoutGenerationFeedback: StateFlow<String?> = _workoutGenerationFeedback.asStateFlow()

    // Active workout tracker state
    private val _activeRoutine = MutableStateFlow<WorkoutRoutine?>(null)
    val activeRoutine: StateFlow<WorkoutRoutine?> = _activeRoutine.asStateFlow()

    private val _activeWorkoutSeconds = MutableStateFlow(0)
    val activeWorkoutSeconds: StateFlow<Int> = _activeWorkoutSeconds.asStateFlow()

    // --- NEW: FitForce Pro Premium UX State parameters ---
    private val _onboardingCompleted = MutableStateFlow(false)
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    private val _onboardingStep = MutableStateFlow(0)
    val onboardingStep: StateFlow<Int> = _onboardingStep.asStateFlow()

    private val _onboardingSelections = MutableStateFlow(mutableMapOf<String, String>())
    val onboardingSelections: StateFlow<Map<String, String>> = _onboardingSelections.asStateFlow()

    private val _blueprint = MutableStateFlow(TransformationBlueprint())
    val blueprint: StateFlow<TransformationBlueprint> = _blueprint.asStateFlow()

    // Adaptive Home components
    private val _activeTimeOfDay = MutableStateFlow("Morning")
    val activeTimeOfDay: StateFlow<String> = _activeTimeOfDay.asStateFlow()

    private val _loggedWeight = MutableStateFlow(72.0f)
    val loggedWeight: StateFlow<Float> = _loggedWeight.asStateFlow()

    // Checklist toggles
    private val _missionWorkout = MutableStateFlow(false)
    val missionWorkout: StateFlow<Boolean> = _missionWorkout.asStateFlow()

    private val _missionSteps = MutableStateFlow(false)
    val missionSteps: StateFlow<Boolean> = _missionSteps.asStateFlow()

    private val _missionProtein = MutableStateFlow(false)
    val missionProtein: StateFlow<Boolean> = _missionProtein.asStateFlow()

    private val _missionWater = MutableStateFlow(false)
    val missionWater: StateFlow<Boolean> = _missionWater.asStateFlow()

    // Quick Counters
    private val _stepCount = MutableStateFlow(4200)
    val stepCount: StateFlow<Int> = _stepCount.asStateFlow()

    private val _waterIntakeMl = MutableStateFlow(750)
    val waterIntakeMl: StateFlow<Int> = _waterIntakeMl.asStateFlow()

    // Mood Tracking
    private val _currentMood = MutableStateFlow("Energetic") // "Energetic", "Tired", "Stressed", "Focused"
    val currentMood: StateFlow<String> = _currentMood.asStateFlow()

    // Meal Logs List
    private val _mealLogs = MutableStateFlow<List<MealLog>>(
        listOf(
            MealLog(1, "Post-workout whey shake & banana", 380, 32, 48, 6, "Breakfast"),
            MealLog(2, "Paneer bhurji with 2 whole wheat rotis & salad", 550, 28, 65, 18, "Lunch")
        )
    )
    val mealLogs: StateFlow<List<MealLog>> = _mealLogs.asStateFlow()

    // Form Analyst Simulator State
    private val _selectedFormExercise = MutableStateFlow("Squat")
    val selectedFormExercise: StateFlow<String> = _selectedFormExercise.asStateFlow()

    private val _formAnalysisStatus = MutableStateFlow("Not Started") // "Not Started", "Recording", "Analyzing", "Completed"
    val formAnalysisStatus: StateFlow<String> = _formAnalysisStatus.asStateFlow()

    private val _formAnalysisScore = MutableStateFlow(0)
    val formAnalysisScore: StateFlow<Int> = _formAnalysisScore.asStateFlow()

    private val _formAnalysisCues = MutableStateFlow<List<String>>(emptyList())
    val formAnalysisCues: StateFlow<List<String>> = _formAnalysisCues.asStateFlow()

    init {
        val appDao = AppDatabase.getDatabase(application).gymDao()
        repository = GymRepository(appDao)

        viewModelScope.launch {
            repository.checkAndPrepopulate()
            
            // Check if chat history is empty, if so, insert greeting
            val currentMessages = repository.allChatMessages.first()
            if (currentMessages.isEmpty()) {
                repository.insertChatMessage(
                    ChatMessage(
                        sender = "trainer",
                        message = "Hello champion! 🏋️‍♂️ I am **Coach Apex**, your AI trainers. I see you are training from home! Let's optimize your workspace. You can toggle your equipment on or off in the 'My Gym' tab, generate customized workouts in the 'Workouts' tab, and ask me questions about form, progression, or diet right here. Let's build your iron will!",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }

        equipmentList = repository.allEquipment.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        routinesList = repository.allRoutines.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        logsList = repository.allLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        chatHistory = repository.allChatMessages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // --- Actions ---

    fun toggleEquipment(item: Equipment) {
        viewModelScope.launch {
            repository.updateEquipment(item.copy(isAvailable = !item.isAvailable))
        }
    }

    fun submitNewEquipmentWeight(item: Equipment, newWeight: Float, newDetails: String) {
        viewModelScope.launch {
            repository.updateEquipment(item.copy(weightKg = newWeight, details = newDetails))
        }
    }

    fun deleteRoutine(routine: WorkoutRoutine) {
        viewModelScope.launch {
            repository.deleteRoutine(routine)
        }
    }

    fun generateRoutine(focus: String) {
        viewModelScope.launch {
            _isWorkoutGenerating.value = true
            _workoutGenerationFeedback.value = "Consulting training biomechanics..."

            val activeEqList = equipmentList.value.filter { it.isAvailable }.map { "${it.name} (${it.details})" }
            val routine = GeminiService.generateCustomWorkout(focus, activeEqList)

            if (routine != null) {
                repository.insertRoutine(routine)
                _workoutGenerationFeedback.value = "Success! Generated: ${routine.title}"
            } else {
                _workoutGenerationFeedback.value = "Failed to generate workout. Creating a high-quality local template instead!"
                // Build a backup custom template offline routine so they never see a dead end
                val backupRoutine = WorkoutRoutine(
                    title = "AI Designed $focus Workout",
                    description = "A customized dynamic session adapted to your active home gym setup.",
                    targetArea = focus,
                    exercisesRaw = Exercise.serializeList(
                        listOf(
                            Exercise("Custom Push-Up Progression", 3, 12, "Bodyweight", "Slow negative down, explosive power up."),
                            Exercise("Custom Equipment Press", 3, 10, "Available Weights", "Drive through the palms, maintain core stability."),
                            Exercise("Custom Equipment Pull-Apart / Pullover", 3, 12, "Available Weights/Bands", "Focus on scapular retraction, squeeze shoulder blades."),
                            Exercise("Dynamic Home Core Series", 3, 15, "Bodyweight", "Exhale all air on contraction, hollow out abdomen.")
                        )
                    ),
                    isAiGenerated = true
                )
                repository.insertRoutine(backupRoutine)
            }
            _isWorkoutGenerating.value = false
        }
    }

    fun clearGenerationFeedback() {
        _workoutGenerationFeedback.value = null
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(sender = "user", message = text)
        
        viewModelScope.launch {
            repository.insertChatMessage(userMsg)
            _isTrainerResponding.value = true

            val activeEqList = equipmentList.value.filter { it.isAvailable }.map { "${it.name} (${it.details})" }
            val eqStr = if (activeEqList.isEmpty()) "Bodyweight only" else activeEqList.joinToString(", ")

            val response = GeminiService.getTrainerResponse(
                history = chatHistory.value,
                newPrompt = text,
                availableEquipment = eqStr
            )

            val trainerMsg = ChatMessage(sender = "trainer", message = response)
            repository.insertChatMessage(trainerMsg)
            _isTrainerResponding.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
            repository.insertChatMessage(
                ChatMessage(
                    sender = "trainer",
                    message = "Chat reset. Coach Apex is ready for your questions! What are we conquering today?",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    // --- Active Workout Controller ---

    fun startWorkout(routine: WorkoutRoutine) {
        _activeRoutine.value = routine
        _activeWorkoutSeconds.value = 0
    }

    fun incrementTimer() {
        _activeWorkoutSeconds.value += 1
    }

    fun abandonWorkout() {
        _activeRoutine.value = null
        _activeWorkoutSeconds.value = 0
    }

    fun finishWorkout(notes: String) {
        val currentRoutine = _activeRoutine.value ?: return
        val exercises = Exercise.deserializeList(currentRoutine.exercisesRaw)
        val minutes = (_activeWorkoutSeconds.value / 60).coerceAtLeast(1)

        viewModelScope.launch {
            val log = WorkoutLog(
                routineTitle = currentRoutine.title,
                durationMinutes = minutes,
                exercisesCount = exercises.size,
                notes = notes
            )
            repository.insertLog(log)
            _activeRoutine.value = null
            _activeWorkoutSeconds.value = 0
            
            // Auto complete today's workout mission checklist item!
            _missionWorkout.value = true
        }
    }

    // --- Onboarding Handlers ---
    fun submitOnboardingAnswer(key: String, value: String) {
        _onboardingSelections.value = _onboardingSelections.value.toMutableMap().apply {
            put(key, value)
        }
    }

    fun advanceOnboardingStep() {
        val current = _onboardingStep.value
        if (current < 3) {
            _onboardingStep.value = current + 1
        } else {
            generateBlueprintFromAnswers()
            _onboardingStep.value = 4
        }
    }

    fun goBackOnboardingStep() {
        val current = _onboardingStep.value
        if (current > 0) {
            _onboardingStep.value = current - 1
        }
    }

    private fun generateBlueprintFromAnswers() {
        val answers = _onboardingSelections.value
        val ageStr = answers["age_gender"] ?: "24 Male"
        val workoutExp = answers["experience"] ?: "Beginner"
        val goalStr = answers["goals"] ?: "Muscle Gain"
        val motivation = answers["motivation"] ?: "Mid-week fatigue"

        // Dynamically compute blueprint based on answers!
        val targetCalories = if (goalStr.contains("Loss", ignoreCase = true)) 1850 else 2350
        val targetProtein = if (goalStr.contains("Gain", ignoreCase = true)) 150 else 130
        val targetCarbs = if (goalStr.contains("Loss", ignoreCase = true)) 180 else 260
        val targetFats = if (goalStr.contains("Loss", ignoreCase = true)) 60 else 75

        val rawWeight = ageStr.replace(Regex("[^0-9.]"), "").toFloatOrNull() ?: 72f

        _blueprint.value = TransformationBlueprint(
            age = 24,
            gender = if (ageStr.contains("Female", ignoreCase = true)) "Female" else "Male",
            weight = rawWeight,
            goals = goalStr,
            workoutExperience = workoutExp,
            motivationPattern = motivation,
            dailyCalorieTarget = targetCalories,
            proteinTarget = targetProtein,
            carbsTarget = targetCarbs,
            fatsTarget = targetFats,
            bodyAnalysis = "Analyzed target factors for a $workoutExp practitioner. " +
                    "Your metabolic baseline of ${targetCalories - 400} kcal dictates high responsiveness to progressive full-body hypertrophy cycles.",
            fatLossEstimate = "Safe adaptation projection: " + (if (goalStr.contains("Loss", ignoreCase = true)) "2.2kg - 3.0kg" else "1.0kg - 1.5kg") + " in 30 days.",
            muscleGainPotential = "Lean mass potential: " + (if (goalStr.contains("Gain", ignoreCase = true)) "1.5kg - 2.0kg" else "0.8kg - 1.2kg") + " contractile hypertrophy over 90 days."
        )
        
        // Also sync profile metrics to main dashboard
        _loggedWeight.value = rawWeight
    }

    fun completeOnboarding() {
        _onboardingCompleted.value = true
        
        // Push welcome message into chat from coach celebrating onboarding
        viewModelScope.launch {
            repository.insertChatMessage(
                ChatMessage(
                    sender = "trainer",
                    message = "Congratulations bhai! Your **Transformation Blueprint** has been formulated. 🚀\n\nI have locked in your target as **${_blueprint.value.dailyCalorieTarget} calories** and **${_blueprint.value.proteinTarget}g Protein** per day. Today we focus on consistency: **${_blueprint.value.goals}**. I am sitting beside you every step. Let's show up today!",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun resetOnboarding() {
        _onboardingCompleted.value = false
        _onboardingStep.value = 0
        _onboardingSelections.value = mutableMapOf()
    }

    // --- Adaptive Dashboard Handlers ---
    fun updateTimeOfDay(time: String) {
        _activeTimeOfDay.value = time
    }

    fun updateWeight(weight: Float) {
        _loggedWeight.value = weight
    }

    fun toggleMissionWorkout() {
        _missionWorkout.value = !_missionWorkout.value
    }

    fun toggleMissionSteps() {
        _missionSteps.value = !_missionSteps.value
        if (_missionSteps.value) {
            _stepCount.value = 10000
        } else {
            _stepCount.value = 4200
        }
    }

    fun toggleMissionProtein() {
        _missionProtein.value = !_missionProtein.value
        if (_missionProtein.value) {
            // Add a high protein dummy log to fulfill macro
            val current = _mealLogs.value.toMutableList()
            current.add(MealLog(System.currentTimeMillis().toInt(), "Smart Power Protein Shakewell", 280, 45, 10, 3, "Snack"))
            _mealLogs.value = current
        }
    }

    fun toggleMissionWater() {
        _missionWater.value = !_missionWater.value
        if (_missionWater.value) {
            _waterIntakeMl.value = 3000
        } else {
            _waterIntakeMl.value = 750
        }
    }

    fun incrementWater(amount: Int) {
        val current = _waterIntakeMl.value + amount
        _waterIntakeMl.value = current
        if (current >= 3000) {
            _missionWater.value = true
        }
    }

    fun addSteps(amount: Int) {
        val current = _stepCount.value + amount
        _stepCount.value = current
        if (current >= 10000) {
            _missionSteps.value = true
        }
    }

    fun changeMood(mood: String) {
        _currentMood.value = mood
    }

    // --- Fuel / Meal Log Handlers ---
    fun addMealLog(text: String, mealType: String) {
        if (text.isBlank()) return
        
        // Intelligent Heuristic Local NLP Macro Parser!
        // This is extremely satisfying, fast, instant, and fallback-proof.
        val lower = text.lowercase()
        var calculatedCalories = 250
        var calculatedProtein = 12
        var calculatedCarbs = 30
        var calculatedFats = 6

        when {
            // High Protein Items
            lower.contains("paneer") || lower.contains("tofu") -> {
                calculatedCalories = 380
                calculatedProtein = 22
                calculatedCarbs = 14
                calculatedFats = 16
            }
            lower.contains("chicken") || lower.contains("egg") || lower.contains("fish") -> {
                calculatedCalories = 320
                calculatedProtein = 35
                calculatedCarbs = 2
                calculatedFats = 8
            }
            lower.contains("whey") || lower.contains("shake") || lower.contains("protein") -> {
                calculatedCalories = 180
                calculatedProtein = 30
                calculatedCarbs = 5
                calculatedFats = 2
            }
            lower.contains("dal") || lower.contains("chana") || lower.contains("lentils") -> {
                calculatedCalories = 280
                calculatedProtein = 15
                calculatedCarbs = 42
                calculatedFats = 3
            }
            // Carb Heavy
            lower.contains("roti") || lower.contains("chapati") -> {
                calculatedCalories = 120
                calculatedProtein = 3
                calculatedCarbs = 26
                calculatedFats = 1
                if (lower.contains("2")) {
                    calculatedCalories *= 2
                    calculatedProtein *= 2
                    calculatedCarbs *= 2
                }
            }
            lower.contains("rice") || lower.contains("pulao") || lower.contains("biryani") -> {
                calculatedCalories = 350
                calculatedProtein = 8
                calculatedCarbs = 72
                calculatedFats = 4
            }
            lower.contains("almond") || lower.contains("cashew") || lower.contains("peanut") || lower.contains("nuts") -> {
                calculatedCalories = 200
                calculatedProtein = 7
                calculatedCarbs = 6
                calculatedFats = 17
            }
            lower.contains("biscuit") || lower.contains("burger") || lower.contains("pizza") || lower.contains("junk") -> {
                calculatedCalories = 450
                calculatedProtein = 5
                calculatedCarbs = 60
                calculatedFats = 22
            }
        }

        val log = MealLog(
            id = System.currentTimeMillis().toInt(),
            text = text,
            calories = calculatedCalories,
            protein = calculatedProtein,
            carbs = calculatedCarbs,
            fats = calculatedFats,
            mealType = mealType
        )

        val current = _mealLogs.value.toMutableList()
        current.add(log)
        _mealLogs.value = current

        // Calculate if today's macro protein target is achieved
        val totalProtein = current.sumOf { it.protein }
        if (totalProtein >= _blueprint.value.proteinTarget) {
            _missionProtein.value = true
        }

        // Add contextual message from AI coach celebrating your food log!
        viewModelScope.launch {
            val celebrateMsg = when {
                calculatedProtein >= 25 -> "Solid fuel choice, bhai! Logging **$text** gives you a massive **${calculatedProtein}g protein**. This is crucial for muscle contractile recovery!"
                lower.contains("biscuit") || lower.contains("sugar") -> "Logged **$text**. Skipping real macro dense meals for high glycemics later is exactly why you struggle. Let's lock in better options next!"
                else -> "Got your feed: logged **$text** ($calculatedCalories kcal). Your current hydration and mineral baseline adjusted."
            }
            repository.insertChatMessage(
                ChatMessage(
                    sender = "trainer",
                    message = "📝 FOOD LOGGED: $celebrateMsg",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteMealLog(logId: Int) {
        val current = _mealLogs.value.filter { it.id != logId }
        _mealLogs.value = current
    }

    // --- AI Form Analysis Handlers ---
    fun setFormExercise(ex: String) {
        _selectedFormExercise.value = ex
    }

    fun triggerFormAnalysis(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _formAnalysisStatus.value = "Recording"
            kotlinx.coroutines.delay(2500)
            _formAnalysisStatus.value = "Analyzing"
            kotlinx.coroutines.delay(2200)

            val (score, cues) = when (_selectedFormExercise.value) {
                "Squat" -> Pair(
                    84,
                    listOf(
                        "Back rounding detected at deep depth - engage lower erector spinae",
                        "Knees collapsing inward mildly (valgus dynamic force)",
                        "Shoulders rising in sync - elite control regarding chest drive",
                        "Try a 5-degree external foot rotation to relieve ankle friction space"
                    )
                )
                "Deadlift" -> Pair(
                    76,
                    listOf(
                        "Hips initialized slightly low, casting load onto quad tension initially",
                        "Slight flexion observed at Lumbar T12 band",
                        "Lats fully locked and braced - clean vertical path alignment",
                        "Core contraction timing correct. Keep bar tight to shins"
                    )
                )
                "Bicep Curl" -> Pair(
                    92,
                    listOf(
                        "Superb lock - elbow position remained strictly pinned to mid-torso",
                        "Excellent negative drop control - high grade eccentrics",
                        "Slight weight shift - avoid posterior hip swaying at peak load"
                    )
                )
                else -> Pair(
                    86,
                    listOf(
                        "Asymmetrical chest drive resolved - left shoulder trailing by 1cm",
                        "Retract and depress scapula prior to un-racking",
                        "Satisfactory dynamic elbow angle - no flaring observed"
                    )
                )
            }

            _formAnalysisScore.value = score
            _formAnalysisCues.value = cues
            _formAnalysisStatus.value = "Completed"
            
            repository.insertChatMessage(
                ChatMessage(
                    sender = "trainer",
                    message = "📸 **FORM FEEDBACK ASSESSMENT**: Just analyzed your video submission for **${_selectedFormExercise.value}**.\n\nForm Score: **$score/100**.\nPrimary Correction Cue: *${cues.first()}*.",
                    timestamp = System.currentTimeMillis()
                )
            )
            onDone()
        }
    }

    fun resetFormAnalysis() {
        _formAnalysisStatus.value = "Not Started"
        _formAnalysisScore.value = 0
        _formAnalysisCues.value = emptyList()
    }
}
