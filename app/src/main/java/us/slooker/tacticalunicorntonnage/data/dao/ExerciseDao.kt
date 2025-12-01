package us.slooker.tacticalunicorntonnage.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import us.slooker.tacticalunicorntonnage.data.model.Exercise
import us.slooker.tacticalunicorntonnage.data.model.ExerciseWithLogs

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises WHERE routineType = :routineType ORDER BY orderIndex ASC")
    fun getExercisesByRoutine(routineType: String): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE id = :exerciseId")
    suspend fun getExerciseById(exerciseId: Long): Exercise?

    @Transaction
    @Query("SELECT * FROM exercises WHERE id = :exerciseId")
    fun getExerciseWithLogs(exerciseId: Long): Flow<ExerciseWithLogs?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: Exercise): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<Exercise>)

    @Update
    suspend fun updateExercise(exercise: Exercise)

    @Delete
    suspend fun deleteExercise(exercise: Exercise)

    @Query("DELETE FROM exercises WHERE routineType = :routineType")
    suspend fun deleteRoutineExercises(routineType: String)

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getExerciseCount(): Int
}
