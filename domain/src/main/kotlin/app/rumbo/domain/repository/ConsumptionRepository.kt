package app.rumbo.domain.repository

import app.rumbo.domain.model.Consumption
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface ConsumptionRepository {
    /** Consumos con `from <= consumedAt < to`. */
    fun observeBetween(from: Instant, to: Instant): Flow<List<Consumption>>
    suspend fun getBetween(from: Instant, to: Instant): List<Consumption>
    suspend fun getLast(): Consumption?
    suspend fun add(consumption: Consumption): Long
    suspend fun delete(id: Long)
}
