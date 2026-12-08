package app.rumbo.data.repository

import app.rumbo.data.local.dao.ConsumptionLogDao
import app.rumbo.data.local.dao.DrinkTypeDao
import app.rumbo.data.local.dao.MilestoneDao
import app.rumbo.data.local.dao.UserGoalDao
import app.rumbo.domain.model.Consumption
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.model.Milestone
import app.rumbo.domain.model.UserGoal
import app.rumbo.domain.repository.ConsumptionRepository
import app.rumbo.domain.repository.DrinkTypeRepository
import app.rumbo.domain.repository.GoalRepository
import app.rumbo.domain.repository.MilestoneRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DrinkTypeRepositoryImpl @Inject constructor(
    private val dao: DrinkTypeDao,
) : DrinkTypeRepository {
    override fun observeActive(): Flow<List<DrinkType>> = dao.observeActive().map { it.map { e -> e.toDomain() } }
    override fun observeQuickAdd(): Flow<List<DrinkType>> = dao.observeQuickAdd().map { it.map { e -> e.toDomain() } }
    override suspend fun getById(id: Long): DrinkType? = dao.getById(id)?.toDomain()
    override suspend fun getAllActive(): List<DrinkType> = dao.getAllActive().map { it.toDomain() }
    override suspend fun upsert(drinkType: DrinkType): Long = dao.upsert(drinkType.toEntity())
    override suspend fun archive(id: Long) = dao.archive(id)
}

class ConsumptionRepositoryImpl @Inject constructor(
    private val dao: ConsumptionLogDao,
) : ConsumptionRepository {
    override fun observeBetween(from: Instant, to: Instant): Flow<List<Consumption>> =
        dao.observeBetween(from, to).map { it.map { e -> e.toDomain() } }
    override suspend fun getBetween(from: Instant, to: Instant): List<Consumption> =
        dao.getBetween(from, to).map { it.toDomain() }
    override suspend fun getLast(): Consumption? = dao.getLast()?.toDomain()
    override suspend fun add(consumption: Consumption): Long = dao.insert(consumption.toEntity())
    override suspend fun delete(id: Long) = dao.delete(id)
}

class GoalRepositoryImpl @Inject constructor(
    private val dao: UserGoalDao,
) : GoalRepository {
    override fun observeActive(): Flow<UserGoal?> = dao.observeActive().map { it?.toDomain() }
    override suspend fun getActive(): UserGoal? = dao.getActive()?.toDomain()
    override suspend fun save(goal: UserGoal): Long = dao.replaceActive(goal.toEntity())
}

class MilestoneRepositoryImpl @Inject constructor(
    private val dao: MilestoneDao,
) : MilestoneRepository {
    override fun observeAll(): Flow<List<Milestone>> = dao.observeAll().map { it.map { e -> e.toDomain() } }
    override suspend fun markUnlocked(key: String, at: Instant) = dao.markUnlocked(key, at)
}
