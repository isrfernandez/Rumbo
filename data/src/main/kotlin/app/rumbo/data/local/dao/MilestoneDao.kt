package app.rumbo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.rumbo.data.local.entity.MilestoneEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface MilestoneDao {
    @Query("SELECT * FROM milestones ORDER BY type, threshold")
    fun observeAll(): Flow<List<MilestoneEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<MilestoneEntity>)

    @Query("UPDATE milestones SET unlockedAt = :at WHERE `key` = :key AND unlockedAt IS NULL")
    suspend fun markUnlocked(key: String, at: Instant)
}
