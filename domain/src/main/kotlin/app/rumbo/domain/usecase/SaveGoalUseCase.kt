package app.rumbo.domain.usecase

import app.rumbo.domain.calc.Baseline
import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.model.UserGoal
import app.rumbo.domain.repository.GoalRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class SaveGoalUseCase @Inject constructor(
    private val goals: GoalRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(mode: GoalMode, dailyLimitUbe: Double, baseline: Baseline): Long {
        val daily = if (mode == GoalMode.ABSTAIN) 0.0 else dailyLimitUbe
        return goals.save(
            UserGoal(
                mode = mode,
                dailyLimitUbe = daily,
                weeklyLimitUbe = daily * 7,
                baselineWeeklyUbe = baseline.weeklyUbe,
                baselineWeeklySpend = baseline.weeklySpend,
                baselineWeeklyKcal = baseline.weeklyKcal,
                startDate = LocalDate.now(clock),
            ),
        )
    }
}
