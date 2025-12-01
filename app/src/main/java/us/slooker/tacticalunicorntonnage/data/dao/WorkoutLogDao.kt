package us.slooker.tacticalunicorntonnage.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import us.slooker.tacticalunicorntonnage.data.model.WorkoutLog

@Dao
interface WorkoutLogDao {
    @Query("SELECT * FROM workout_logs WHERE exerciseId = :exerciseId ORDER BY date DESC")
    fun getLogsByExercise(exerciseId: Long): Flow<List<WorkoutLog>>

    @Query("""
        SELECT * FROM workout_logs
        WHERE exerciseId = :exerciseId
        ORDER BY date DESC
        LIMIT 1
    """)
    suspend fun getLastLogForExercise(exerciseId: Long): WorkoutLog?

    @Query("""
        SELECT * FROM workout_logs
        WHERE exerciseId = :exerciseId AND setNumber = :setNumber
        ORDER BY date DESC
        LIMIT 1
    """)
    suspend fun getLastLogForExerciseAndSet(exerciseId: Long, setNumber: Int): WorkoutLog?

    @Query("SELECT * FROM workout_logs WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getLogsByDateRange(startDate: Long, endDate: Long): Flow<List<WorkoutLog>>

    @Query("SELECT * FROM workout_logs WHERE routineType = :routineType ORDER BY date DESC")
    fun getLogsByRoutine(routineType: String): Flow<List<WorkoutLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WorkoutLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<WorkoutLog>)

    @Update
    suspend fun updateLog(log: WorkoutLog)

    @Delete
    suspend fun deleteLog(log: WorkoutLog)

    @Query("DELETE FROM workout_logs WHERE date < :beforeDate")
    suspend fun deleteOldLogs(beforeDate: Long)
}
