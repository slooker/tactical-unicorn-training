package us.slooker.tacticalunicorntonnage.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import us.slooker.tacticalunicorntonnage.data.dao.*
import us.slooker.tacticalunicorntonnage.data.model.*
import kotlin.math.ceil

class WorkoutRepository(
    private val userProfileDao: UserProfileDao,
    private val exerciseDao: ExerciseDao,
    private val workoutLogDao: WorkoutLogDao,
    private val workoutSessionDao: WorkoutSessionDao
) {
    // User Profile
    fun getCurrentProfile(): Flow<UserProfile?> = userProfileDao.getCurrentProfile()
    suspend fun insertProfile(profile: UserProfile) = userProfileDao.insertProfile(profile)
    suspend fun updateProfile(profile: UserProfile) = userProfileDao.updateProfile(profile)

    // Exercises
    fun getExercisesByRoutine(routineType: String): Flow<List<Exercise>> =
        exerciseDao.getExercisesByRoutine(routineType)

    suspend fun getExerciseById(exerciseId: Long): Exercise? =
        exerciseDao.getExerciseById(exerciseId)

    fun getExerciseWithLogs(exerciseId: Long): Flow<ExerciseWithLogs?> =
        exerciseDao.getExerciseWithLogs(exerciseId)

    suspend fun insertExercise(exercise: Exercise) = exerciseDao.insertExercise(exercise)
    suspend fun insertExercises(exercises: List<Exercise>) = exerciseDao.insertExercises(exercises)
    suspend fun updateExercise(exercise: Exercise) = exerciseDao.updateExercise(exercise)
    suspend fun deleteExercise(exercise: Exercise) = exerciseDao.deleteExercise(exercise)
    suspend fun getExerciseCount() = exerciseDao.getExerciseCount()

    suspend fun populateExercises() {
        val routineAExercises = listOf(
            Exercise(
                name = "Warm-up Stretches",
                routineType = "A",
                orderIndex = 0,
                targetSets = 1,
                targetReps = "Complete",
                targetRPE = "N/A",
                safetyNotes = "5-10 minutes of light stretching and mobility work",
                category = "Warmup",
                isBodyweight = true,
                version = "1.0"
            ),
            Exercise(
                name = "Leg Press",
                routineType = "A",
                orderIndex = 1,
                targetSets = 3,
                targetReps = "10-12",
                targetRPE = "7-8",
                safetyNotes = "NEVER lock out the knees at the top. Use a light initial weight (RPE 6) to establish safe depth.",
                category = "Lower",
                version = "1.0"
            ),
            Exercise(
                name = "Dumbbell Bench Press",
                routineType = "A",
                orderIndex = 2,
                targetSets = 3,
                targetReps = "10-12",
                targetRPE = "7-8",
                safetyNotes = "Control the descent. Stop elbow travel slightly above the body line to protect shoulders.",
                category = "Push",
                version = "1.0"
            ),
            Exercise(
                name = "Machine Shoulder Press",
                routineType = "A",
                orderIndex = 3,
                targetSets = 3,
                targetReps = "10-12",
                targetRPE = "7-8",
                safetyNotes = "Use a machine for stability. If shoulders hurt, reduce weight immediately.",
                category = "Push",
                version = "1.0"
            ),
            Exercise(
                name = "Dumbbell Walking Lunges",
                routineType = "A",
                orderIndex = 4,
                targetSets = 3,
                targetReps = "10 per leg",
                targetRPE = "7-8",
                safetyNotes = "Start with bodyweight only until balance and knee comfort are confirmed. Focus on control.",
                category = "Lower",
                version = "1.0"
            ),
            Exercise(
                name = "Triceps Pushdown",
                routineType = "A",
                orderIndex = 5,
                targetSets = 3,
                targetReps = "12-15",
                targetRPE = "7-8",
                safetyNotes = "Use a rope or straight bar. Focus on muscle contraction, not joint movement.",
                category = "Push",
                version = "1.0"
            ),
            Exercise(
                name = "Cardio",
                routineType = "A",
                orderIndex = 6,
                targetSets = 1,
                targetReps = "25-30 min",
                targetRPE = "N/A",
                safetyNotes = "Brisk Walking (incline optional).",
                category = "Cardio",
                isBodyweight = true,
                version = "1.0"
            )
        )

        val routineBExercises = listOf(
            Exercise(
                name = "Warm-up Stretches",
                routineType = "B",
                orderIndex = 0,
                targetSets = 1,
                targetReps = "Complete",
                targetRPE = "N/A",
                safetyNotes = "5-10 minutes of light stretching and mobility work",
                category = "Warmup",
                isBodyweight = true,
                version = "1.0"
            ),
            Exercise(
                name = "Seated Cable Row",
                routineType = "B",
                orderIndex = 1,
                targetSets = 3,
                targetReps = "10-12",
                targetRPE = "7-8",
                safetyNotes = "Focus on squeezing the shoulder blades together, not just pulling with the arms.",
                category = "Pull",
                version = "1.0"
            ),
            Exercise(
                name = "Lat Pulldown (Machine)",
                routineType = "B",
                orderIndex = 2,
                targetSets = 3,
                targetReps = "10-12",
                targetRPE = "7-8",
                safetyNotes = "Pull to the upper chest, keeping the torso upright and stable.",
                category = "Pull",
                version = "1.0"
            ),
            Exercise(
                name = "Hamstring Curl (Machine)",
                routineType = "B",
                orderIndex = 3,
                targetSets = 3,
                targetReps = "10-12",
                targetRPE = "7-8",
                safetyNotes = "Excellent for knee stabilization. Focus on a slow, controlled negative (return).",
                category = "Lower",
                version = "1.0"
            ),
            Exercise(
                name = "Leg Extension (Machine)",
                routineType = "B",
                orderIndex = 4,
                targetSets = 3,
                targetReps = "12-15",
                targetRPE = "7-8",
                safetyNotes = "Use light loads. If sharp knee pain occurs, SKIP this exercise.",
                category = "Lower",
                version = "1.0"
            ),
            Exercise(
                name = "Dumbbell Bicep Curl",
                routineType = "B",
                orderIndex = 5,
                targetSets = 3,
                targetReps = "12-15",
                targetRPE = "7-8",
                safetyNotes = "Keep elbows close to the body. Control the descent.",
                category = "Pull",
                version = "1.0"
            ),
            Exercise(
                name = "Plank",
                routineType = "B",
                orderIndex = 6,
                targetSets = 3,
                targetReps = "Max Hold",
                targetRPE = "7-8",
                safetyNotes = "Focus on bracing the core. Do not let hips sag or rise too high. 90 seconds rest between sets.",
                category = "Core",
                isBodyweight = true,
                isTimeBasedExercise = true,
                version = "1.0"
            ),
            Exercise(
                name = "Cardio",
                routineType = "B",
                orderIndex = 7,
                targetSets = 1,
                targetReps = "25-30 min",
                targetRPE = "N/A",
                safetyNotes = "Brisk Walking (incline optional).",
                category = "Cardio",
                isBodyweight = true,
                version = "1.0"
            )
        )

        insertExercises(routineAExercises + routineBExercises)
    }

    // Workout Logs
    fun getLogsByExercise(exerciseId: Long): Flow<List<WorkoutLog>> =
        workoutLogDao.getLogsByExercise(exerciseId)

    suspend fun getLastLogForExercise(exerciseId: Long): WorkoutLog? =
        workoutLogDao.getLastLogForExercise(exerciseId)

    suspend fun getLastLogForExerciseAndSet(exerciseId: Long, setNumber: Int): WorkoutLog? =
        workoutLogDao.getLastLogForExerciseAndSet(exerciseId, setNumber)

    fun getLogsByRoutine(routineType: String): Flow<List<WorkoutLog>> =
        workoutLogDao.getLogsByRoutine(routineType)

    suspend fun insertLog(log: WorkoutLog) = workoutLogDao.insertLog(log)
    suspend fun insertLogs(logs: List<WorkoutLog>) = workoutLogDao.insertLogs(logs)
    suspend fun updateLog(log: WorkoutLog) = workoutLogDao.updateLog(log)
    suspend fun deleteLog(log: WorkoutLog) = workoutLogDao.deleteLog(log)

    // Workout Sessions
    fun getCurrentSession(): Flow<WorkoutSession?> = workoutSessionDao.getCurrentSession()
    fun getCompletedSessions(): Flow<List<WorkoutSession>> = workoutSessionDao.getCompletedSessions()
    suspend fun getSessionById(sessionId: Long) = workoutSessionDao.getSessionById(sessionId)
    suspend fun insertSession(session: WorkoutSession) = workoutSessionDao.insertSession(session)
    suspend fun updateSession(session: WorkoutSession) = workoutSessionDao.updateSession(session)
    suspend fun completeSession(sessionId: Long, endTime: Long) =
        workoutSessionDao.completeSession(sessionId, endTime)
    suspend fun deleteWorkoutSession(session: WorkoutSession) {
        // Delete associated logs first
        val logs = workoutLogDao.getLogsByDateRange(session.startTime, session.endTime ?: System.currentTimeMillis()).first()
        logs.forEach { log ->
            workoutLogDao.deleteLog(log)
        }
        // Then delete the session
        workoutSessionDao.deleteSession(session)
    }

    // Progressive Overload Logic
    suspend fun calculateSuggestedWeight(exerciseId: Long, setNumber: Int): Double {
        val exercise = getExerciseById(exerciseId)

        // Don't suggest weights for bodyweight exercises
        if (exercise?.isBodyweight == true) {
            return 0.0
        }

        val lastLog = getLastLogForExerciseAndSet(exerciseId, setNumber)
        if (lastLog == null) {
            return 0.0 // First time doing this exercise
        }

        // If previous weight was 0, return 0 (was bodyweight or first time)
        if (lastLog.weight == 0.0) {
            return 0.0
        }

        // Progressive overload based on RPE
        val newWeight = when (lastLog.rpe) {
            "Too easy" -> {
                // Too easy, increase weight by 7.5%
                lastLog.weight * 1.075
            }
            "Just right" -> {
                // Perfect range, small increase of 2.5%
                lastLog.weight * 1.025
            }
            "Too hard" -> {
                // Too hard, decrease weight by 5%
                lastLog.weight * 0.95
            }
            else -> {
                // No RPE data or unknown value, keep same weight
                lastLog.weight * 1.025
            }
        }

        // Ensure we always have at least a 5 lb increase for "too easy"
        // and at least maintain weight for "just right"
        return when (lastLog.rpe) {
            "Too easy" -> maxOf(newWeight, lastLog.weight + 5.0)
            "Just right" -> maxOf(newWeight, lastLog.weight + 2.5)
            else -> newWeight
        }
    }

    suspend fun getSuggestedWeightRounded(exerciseId: Long, setNumber: Int): Double {
        val suggested = calculateSuggestedWeight(exerciseId, setNumber)
        // Round to nearest 5 lbs
        return ceil(suggested / 5.0) * 5.0
    }

    // Get next routine to perform (alternating A/B)
    suspend fun getNextRoutineType(): String {
        val sessions = workoutSessionDao.getCompletedSessions()
        // This is a simplified version; in real implementation, collect the flow
        // For now, default to "A"
        return "A"
    }
}
