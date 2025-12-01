package us.slooker.tacticalunicorntonnage.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercises",
    indices = [Index(value = ["name", "routineType"], unique = true)]
)
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val routineType: String, // "A" or "B"
    val orderIndex: Int, // Order in the routine
    val targetSets: Int,
    val targetReps: String, // e.g., "10-12" or "10 per leg" or "Max Hold"
    val targetRPE: String, // e.g., "7-8"
    val safetyNotes: String,
    val category: String, // Push, Pull, Lower, Core, Cardio, Warmup
    val isBodyweight: Boolean = false,
    val isTimeBasedExercise: Boolean = false, // For plank, holds, etc
    val version: String = "1.0" // For tracking routine versions
)
