package us.slooker.tacticalunicorntonnage.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val age: Int,
    val currentWeight: Double,
    val fitnessLevel: String, // Beginner, Intermediate, Advanced
    val conditions: String, // e.g., "Osteoarthritis (Knees/Shoulders)"
    val goals: String, // e.g., "Build Muscle & Lose Weight"
    val weeklySchedule: Int = 3, // Days per week
    val weeksOnCurrentRoutine: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)
