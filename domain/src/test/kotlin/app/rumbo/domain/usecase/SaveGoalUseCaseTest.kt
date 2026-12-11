package app.rumbo.domain.usecase

import app.rumbo.domain.calc.Baseline
import app.rumbo.domain.calc.baseline
import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.model.UserGoal
import app.rumbo.domain.repository.GoalRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveGoalUseCaseTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-11T19:00:00Z"), ZoneId.of("Europe/Madrid"))
    private val stored = MutableStateFlow<UserGoal?>(null)
    private val goals = object : GoalRepository {
        override fun observeActive() = stored
        override suspend fun getActive() = stored.value
        override suspend fun save(goal: UserGoal): Long { stored.value = goal; return 1 }
    }
    private val save = SaveGoalUseCase(goals, clock)
    private val base = Baseline(weeklyUbe = 28.0, weeklySpend = 70.0, weeklyKcal = 2_000)

    @Test
    fun `primer objetivo empieza hoy en la etapa 1`() = runTest {
        save(GoalMode.REDUCE, 3.0, base)
        val goal = stored.value!!
        assertEquals(LocalDate.of(2026, 12, 11), goal.startDate)
        assertEquals(1, goal.currentStage)
        assertEquals(21.0, goal.weeklyLimitUbe, 0.0)
        assertEquals(base, goal.baseline)
    }

    @Test
    fun `editar conserva la fecha de inicio y la etapa`() = runTest {
        val previous = UserGoal(
            mode = GoalMode.REDUCE, dailyLimitUbe = 3.0, weeklyLimitUbe = 21.0,
            baselineWeeklyUbe = 28.0, baselineWeeklySpend = 70.0, baselineWeeklyKcal = 2_000,
            startDate = LocalDate.of(2026, 12, 1), currentStage = 2,
        )
        save(GoalMode.REDUCE, 2.0, previous.baseline, previous)
        val goal = stored.value!!
        assertEquals(LocalDate.of(2026, 12, 1), goal.startDate)
        assertEquals(2, goal.currentStage)
        assertEquals(2.0, goal.dailyLimitUbe, 0.0)
        assertEquals(14.0, goal.weeklyLimitUbe, 0.0)
    }

    @Test
    fun `pasar a dejarlo conserva el inicio pero limita a cero`() = runTest {
        val previous = UserGoal(
            mode = GoalMode.REDUCE, dailyLimitUbe = 3.0, weeklyLimitUbe = 21.0,
            baselineWeeklyUbe = 28.0, baselineWeeklySpend = 70.0, baselineWeeklyKcal = 2_000,
            startDate = LocalDate.of(2026, 12, 1), currentStage = 3,
        )
        save(GoalMode.ABSTAIN, 3.0, previous.baseline, previous)
        val goal = stored.value!!
        assertEquals(LocalDate.of(2026, 12, 1), goal.startDate)
        assertEquals(1, goal.currentStage)
        assertEquals(0.0, goal.dailyLimitUbe, 0.0)
        assertEquals(0.0, goal.weeklyLimitUbe, 0.0)
    }
}
