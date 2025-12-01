package us.slooker.tacticalunicorntonnage.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class ExerciseWithLogs(
    @Embedded val exercise: Exercise,
    @Relation(
        parentColumn = "id",
        entityColumn = "exerciseId"
    )
    val logs: List<WorkoutLog>
)

data class WorkoutSessionWithLogs(
    @Embedded val session: WorkoutSession,
    @Relation(
        parentColumn = "id",
        entityColumn = "id"
    )
    val logs: List<WorkoutLog>
)

data class ExerciseProgress(
    val exerciseId: Long,
    val exerciseName: String,
    val lastWeight: Double,
    val lastReps: Int,
    val lastRPE: Int,
    val suggestedWeight: Double,
    val progressPercentage: Double
)
