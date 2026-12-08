package app.rumbo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import app.rumbo.data.local.entity.UserGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserGoalDao {
    @Query("SELECT * FROM user_goals WHERE isActive = 1 ORDER BY id DESC LIMIT 1")
    fun observeActive(): Flow<UserGoalEntity?>

    @Query("SELECT * FROM user_goals WHERE isActive = 1 ORDER BY id DESC LIMIT 1")
    suspend fun getActive(): UserGoalEntity?

    @Query("UPDATE user_goals SET isActive = 0")
    suspend fun deactivateAll()

    @Insert
    suspend fun insert(entity: UserGoalEntity): Long

    /** Guarda un objetivo nuevo como el único activo; los anteriores quedan como histórico. */
    @Transaction
    suspend fun replaceActive(entity: UserGoalEntity): Long {
        deactivateAll()
        return insert(entity.copy(id = 0, isActive = true))
    }
}
