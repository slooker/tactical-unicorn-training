package us.slooker.tacticalunicorntonnage.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import us.slooker.tacticalunicorntonnage.data.WorkoutDatabase
import us.slooker.tacticalunicorntonnage.data.model.*
import us.slooker.tacticalunicorntonnage.repository.WorkoutRepository

data class WorkoutUiState(
    val currentRoutine: String = "A",
    val exercises: List<Exercise> = emptyList(),
    val currentSession: WorkoutSession? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val completedSessions: List<WorkoutSession> = emptyList(),
    val userProfile: UserProfile? = null
)

data class ExerciseSetState(
    val exerciseId: Long,
    val setNumber: Int,
    val suggestedWeight: Double,
    val weight: Double = 0.0,
    val reps: Int = 0,
    val targetReps: Int = 0,
    val rpe: String = "Just right",
    val isCompleted: Boolean = false
)

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: WorkoutRepository
    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    private val _currentExerciseSets = MutableStateFlow<Map<Long, List<ExerciseSetState>>>(emptyMap())
    val currentExerciseSets: StateFlow<Map<Long, List<ExerciseSetState>>> = _currentExerciseSets.asStateFlow()

    init {
        val database = WorkoutDatabase.getDatabase(application)
        repository = WorkoutRepository(
            database.userProfileDao(),
            database.exerciseDao(),
            database.workoutLogDao(),
            database.workoutSessionDao()
        )

        // Ensure exercises are populated
        viewModelScope.launch {
            val count = repository.getExerciseCount()
            if (count == 0) {
                repository.populateExercises()
            }
        }

        viewModelScope.launch {
            repository.getCurrentProfile().collect { profile ->
                _uiState.update { it.copy(userProfile = profile) }
            }
        }

        viewModelScope.launch {
            repository.getCompletedSessions().collect { sessions ->
                _uiState.update { it.copy(completedSessions = sessions) }
            }
        }

        viewModelScope.launch {
            repository.getCurrentSession().collect { session ->
                _uiState.update { it.copy(currentSession = session) }
                session?.let {
                    loadRoutineExercises(it.routineType)
                }
            }
        }
    }

    fun loadRoutineExercises(routineType: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, currentRoutine = routineType) }
            repository.getExercisesByRoutine(routineType).collect { exercises ->
                _uiState.update {
                    it.copy(
                        exercises = exercises,
                        isLoading = false
                    )
                }
                initializeExerciseSets(exercises)
            }
        }
    }

    private suspend fun initializeExerciseSets(exercises: List<Exercise>) {
        val setsMap = mutableMapOf<Long, List<ExerciseSetState>>()
        exercises.forEach { exercise ->
            val sets = mutableListOf<ExerciseSetState>()
            // Parse target reps - extract first number from string like "10-12" or "10"
            val targetReps = exercise.targetReps.split("-", " ").firstOrNull()?.toIntOrNull() ?: 10

            for (setNum in 1..exercise.targetSets) {
                val suggestedWeight = repository.getSuggestedWeightRounded(exercise.id, setNum)
                // Round to nearest 5 lbs
                val roundedWeight = (suggestedWeight / 5.0).toInt() * 5.0
                sets.add(
                    ExerciseSetState(
                        exerciseId = exercise.id,
                        setNumber = setNum,
                        suggestedWeight = roundedWeight,
                        weight = roundedWeight,
                        reps = targetReps,
                        targetReps = targetReps
                    )
                )
            }
            setsMap[exercise.id] = sets
        }
        _currentExerciseSets.value = setsMap
    }

    fun startWorkout(routineType: String) {
        viewModelScope.launch {
            val session = WorkoutSession(
                routineType = routineType,
                startTime = System.currentTimeMillis(),
                isCompleted = false
            )
            repository.insertSession(session)
            loadRoutineExercises(routineType)
        }
    }

    fun updateSetWeight(exerciseId: Long, setNumber: Int, weight: Double) {
        val currentSets = _currentExerciseSets.value[exerciseId] ?: return
        // Round to nearest 5 lbs
        val roundedWeight = (weight / 5.0).toInt() * 5.0
        val updatedSets = currentSets.map { set ->
            if (set.setNumber == setNumber) {
                set.copy(weight = roundedWeight)
            } else {
                set
            }
        }
        _currentExerciseSets.update { it + (exerciseId to updatedSets) }
    }

    fun updateSetReps(exerciseId: Long, setNumber: Int, reps: Int) {
        val currentSets = _currentExerciseSets.value[exerciseId] ?: return
        val updatedSets = currentSets.map { set ->
            if (set.setNumber == setNumber) {
                set.copy(reps = reps)
            } else {
                set
            }
        }
        _currentExerciseSets.update { it + (exerciseId to updatedSets) }
    }

    fun updateSetRPE(exerciseId: Long, setNumber: Int, rpe: String) {
        val currentSets = _currentExerciseSets.value[exerciseId] ?: return
        val updatedSets = currentSets.map { set ->
            if (set.setNumber == setNumber) {
                set.copy(rpe = rpe)
            } else {
                set
            }
        }
        _currentExerciseSets.update { it + (exerciseId to updatedSets) }
    }

    fun completeSet(exerciseId: Long, setNumber: Int) {
        viewModelScope.launch {
            val sets = _currentExerciseSets.value[exerciseId] ?: return@launch
            val set = sets.find { it.setNumber == setNumber } ?: return@launch
            val exercise = repository.getExerciseById(exerciseId) ?: return@launch

            val log = WorkoutLog(
                exerciseId = exerciseId,
                exerciseName = exercise.name,
                routineType = exercise.routineType,
                date = System.currentTimeMillis(),
                setNumber = setNumber,
                reps = set.reps,
                weight = set.weight,
                rpe = set.rpe,
                completedSuccessfully = true
            )

            repository.insertLog(log)

            // Mark set as completed
            val updatedSets = sets.map { s ->
                if (s.setNumber == setNumber) {
                    s.copy(isCompleted = true)
                } else {
                    s
                }
            }
            _currentExerciseSets.update { it + (exerciseId to updatedSets) }
        }
    }

    fun completeWorkout() {
        viewModelScope.launch {
            val session = _uiState.value.currentSession ?: return@launch
            repository.completeSession(session.id, System.currentTimeMillis())
        }
    }

    fun createOrUpdateProfile(
        age: Int,
        weight: Double,
        fitnessLevel: String,
        conditions: String,
        goals: String
    ) {
        viewModelScope.launch {
            val profile = UserProfile(
                age = age,
                currentWeight = weight,
                fitnessLevel = fitnessLevel,
                conditions = conditions,
                goals = goals
            )
            repository.insertProfile(profile)
        }
    }

    fun getNextRoutineType(): String {
        val sessions = _uiState.value.completedSessions
        if (sessions.isEmpty()) return "A"

        val lastRoutine = sessions.firstOrNull()?.routineType ?: "B"
        return if (lastRoutine == "A") "B" else "A"
    }

    suspend fun getLogsForSession(session: WorkoutSession): List<WorkoutLog> {
        val startDate = session.startTime
        val endDate = session.endTime ?: System.currentTimeMillis()
        // Get the first emission from the Flow and filter by date
        return repository.getLogsByRoutine(session.routineType)
            .first()
            .filter { log ->
                log.date in startDate..endDate
            }
    }

    fun deleteWorkoutSession(session: WorkoutSession) {
        viewModelScope.launch {
            repository.deleteWorkoutSession(session)
        }
    }
}
