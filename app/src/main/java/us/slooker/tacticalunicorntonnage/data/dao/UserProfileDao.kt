package us.slooker.tacticalunicorntonnage.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import us.slooker.tacticalunicorntonnage.data.model.UserProfile

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile ORDER BY id DESC LIMIT 1")
    fun getCurrentProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile): Long

    @Update
    suspend fun updateProfile(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun deleteAll()
}
