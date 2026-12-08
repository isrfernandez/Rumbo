package app.rumbo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import app.rumbo.data.local.entity.DrinkTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DrinkTypeDao {
    @Query("SELECT * FROM drink_types WHERE isArchived = 0 ORDER BY sortOrder, name")
    fun observeActive(): Flow<List<DrinkTypeEntity>>

    @Query("SELECT * FROM drink_types WHERE isArchived = 0 AND isQuickAdd = 1 ORDER BY sortOrder")
    fun observeQuickAdd(): Flow<List<DrinkTypeEntity>>

    @Query("SELECT * FROM drink_types WHERE isArchived = 0 ORDER BY sortOrder, name")
    suspend fun getAllActive(): List<DrinkTypeEntity>

    @Query("SELECT * FROM drink_types WHERE id = :id")
    suspend fun getById(id: Long): DrinkTypeEntity?

    @Upsert
    suspend fun upsert(entity: DrinkTypeEntity): Long

    @Insert
    suspend fun insertAll(entities: List<DrinkTypeEntity>)

    @Query("UPDATE drink_types SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: Long)
}
