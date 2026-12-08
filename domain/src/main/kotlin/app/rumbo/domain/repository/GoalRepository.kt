package app.rumbo.domain.repository

import app.rumbo.domain.model.UserGoal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    fun observeActive(): Flow<UserGoal?>
    suspend fun getActive(): UserGoal?
    suspend fun save(goal: UserGoal): Long
}
