package app.rumbo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import app.rumbo.data.local.entity.ConsumptionLogEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface ConsumptionLogDao {
    @Query("SELECT * FROM consumption_logs WHERE consumedAt >= :from AND consumedAt < :to ORDER BY consumedAt DESC")
    fun observeBetween(from: Instant, to: Instant): Flow<List<ConsumptionLogEntity>>

    @Query("SELECT * FROM consumption_logs WHERE consumedAt >= :from AND consumedAt < :to ORDER BY consumedAt DESC")
    suspend fun getBetween(from: Instant, to: Instant): List<ConsumptionLogEntity>

    @Query("SELECT * FROM consumption_logs ORDER BY consumedAt DESC LIMIT 1")
    suspend fun getLast(): ConsumptionLogEntity?

    @Insert
    suspend fun insert(entity: ConsumptionLogEntity): Long

    @Query("DELETE FROM consumption_logs WHERE id = :id")
    suspend fun delete(id: Long)
}
