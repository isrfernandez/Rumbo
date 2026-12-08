package app.rumbo.domain.calc

import app.rumbo.domain.model.DayStatus
import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.model.UserGoal

object DayStatusResolver {
    private const val NEAR_LIMIT_RATIO = 0.75
    private const val EPSILON = 1e-6

    fun resolve(goal: UserGoal, todayUbe: Double): DayStatus = when {
        todayUbe <= EPSILON -> DayStatus.CLEAR
        goal.mode == GoalMode.ABSTAIN -> DayStatus.OVER_LIMIT
        todayUbe > goal.dailyLimitUbe + EPSILON -> DayStatus.OVER_LIMIT
        todayUbe >= goal.dailyLimitUbe * NEAR_LIMIT_RATIO -> DayStatus.NEAR_LIMIT
        else -> DayStatus.ON_TRACK
    }
}
