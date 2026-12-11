package app.rumbo.domain.usecase

import app.rumbo.domain.calc.Baseline
import app.rumbo.domain.calc.BaselineCalculator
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
    /**
     * Guarda el objetivo como el único activo.
     *
     * @param previous objetivo que se está editando. Si se indica, se conserva su fecha de inicio
     *   para que la racha, el ahorro y los hitos no vuelvan a cero al ajustar la meta. Si se pasa
     *   de reducir a dejarlo (o al revés), la etapa vuelve a la 1.
     */
    suspend operator fun invoke(
        mode: GoalMode,
        dailyLimitUbe: Double,
        baseline: Baseline,
        previous: UserGoal? = null,
    ): Long {
        val daily = if (mode == GoalMode.ABSTAIN) 0.0 else dailyLimitUbe
        return goals.save(
            UserGoal(
                mode = mode,
                dailyLimitUbe = daily,
                weeklyLimitUbe = if (mode == GoalMode.ABSTAIN) 0.0 else BaselineCalculator.weeklyLimit(baseline, daily),
                baselineWeeklyUbe = baseline.weeklyUbe,
                baselineWeeklySpend = baseline.weeklySpend,
                baselineWeeklyKcal = baseline.weeklyKcal,
                startDate = previous?.startDate ?: LocalDate.now(clock),
                currentStage = previous?.takeIf { it.mode == mode }?.currentStage ?: 1,
            ),
        )
    }
}
