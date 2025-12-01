package us.slooker.tacticalunicorntonnage.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_logs")
data class WorkoutLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val exerciseId: Long,
    val exerciseName: String,
    val routineType: String, // "A" or "B"
    val date: Long = System.currentTimeMillis(),
    val setNumber: Int,
    val reps: Int,
    val weight: Double, // 0 for bodyweight exercises
    val rpe: String, // "Too easy", "Just right", "Too hard"
    val notes: String = "",
    val completedSuccessfully: Boolean = true
)
