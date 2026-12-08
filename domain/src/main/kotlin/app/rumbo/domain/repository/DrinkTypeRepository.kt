package app.rumbo.domain.repository

import app.rumbo.domain.model.DrinkType
import kotlinx.coroutines.flow.Flow

interface DrinkTypeRepository {
    fun observeActive(): Flow<List<DrinkType>>
    fun observeQuickAdd(): Flow<List<DrinkType>>
    suspend fun getById(id: Long): DrinkType?
    suspend fun getAllActive(): List<DrinkType>
    suspend fun upsert(drinkType: DrinkType): Long
    suspend fun archive(id: Long)
}
