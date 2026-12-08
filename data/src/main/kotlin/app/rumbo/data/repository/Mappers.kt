package app.rumbo.data.repository

import app.rumbo.data.local.entity.ConsumptionLogEntity
import app.rumbo.data.local.entity.DrinkTypeEntity
import app.rumbo.data.local.entity.MilestoneEntity
import app.rumbo.data.local.entity.UserGoalEntity
import app.rumbo.domain.model.Consumption
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.model.Milestone
import app.rumbo.domain.model.UserGoal

internal fun DrinkTypeEntity.toDomain() = DrinkType(
    id, name, category, servingName, volumeMl, abvPercent, price, kcal, isQuickAdd, sortOrder, isArchived,
)

internal fun DrinkType.toEntity() = DrinkTypeEntity(
    id, name, category, servingName, volumeMl, abvPercent, price, kcal, isQuickAdd, sortOrder, isArchived,
)

internal fun ConsumptionLogEntity.toDomain() = Consumption(
    id, drinkTypeId, quantity, volumeMl, abvPercent, price, kcal, consumedAt, source, note,
)

internal fun Consumption.toEntity() = ConsumptionLogEntity(
    id, drinkTypeId, quantity, volumeMl, abvPercent, price, kcal, consumedAt, source, note,
)

internal fun UserGoalEntity.toDomain() = UserGoal(
    id, mode, dailyLimitUbe, weeklyLimitUbe, baselineWeeklyUbe, baselineWeeklySpend, baselineWeeklyKcal,
    startDate, currentStage, isActive,
)

internal fun UserGoal.toEntity() = UserGoalEntity(
    id, mode, dailyLimitUbe, weeklyLimitUbe, baselineWeeklyUbe, baselineWeeklySpend, baselineWeeklyKcal,
    startDate, currentStage, isActive,
)

internal fun MilestoneEntity.toDomain() = Milestone(id, key, type, title, description, threshold, unlockedAt)
