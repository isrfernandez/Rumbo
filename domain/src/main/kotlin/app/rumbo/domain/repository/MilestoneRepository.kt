package app.rumbo.domain.repository

import app.rumbo.domain.model.Milestone
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface MilestoneRepository {
    fun observeAll(): Flow<List<Milestone>>
    suspend fun markUnlocked(key: String, at: Instant)
}
