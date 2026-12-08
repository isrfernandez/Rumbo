package app.rumbo.domain.calc

import app.rumbo.domain.model.DayStatus
import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.model.UserGoal
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressCalculatorTest {
    private val start = LocalDate.of(2026, 12, 1)

    private fun goal(mode: GoalMode = GoalMode.REDUCE, limit: Double = 2.0) = UserGoal(
        mode = mode, dailyLimitUbe = limit, weeklyLimitUbe = limit * 7,
        baselineWeeklyUbe = 21.0, baselineWeeklySpend = 70.0, baselineWeeklyKcal = 3500,
        startDate = start,
    )

    @Test fun `ahorro es linea base prorrateada menos gasto`() {
        // 70 €/semana = 10 €/día; 7 días = 70 €; gastado 12 € -> 58 €
        assertEquals(58.0, ProgressCalculator.savings(goal(), 7.0, 12.0), 1e-9)
    }

    @Test fun `el ahorro nunca es negativo`() {
        assertEquals(0.0, ProgressCalculator.savings(goal(), 1.0, 50.0), 0.0)
    }

    @Test fun `calorias evitadas`() {
        assertEquals(900.0, ProgressCalculator.avoidedKcal(goal(), 2.0, 100.0), 1e-9)
    }

    @Test fun `racha cuenta dias seguidos dentro del limite hasta hoy`() {
        val today = LocalDate.of(2026, 12, 8)
        val ube = mapOf(
            LocalDate.of(2026, 12, 3) to 5.0, // se pasó
            LocalDate.of(2026, 12, 5) to 1.6,
            LocalDate.of(2026, 12, 8) to 2.0, // justo en el límite: cuenta
        )
        assertEquals(5, ProgressCalculator.currentStreak(goal(), ube, today))
        assertEquals(5, ProgressCalculator.bestStreak(goal(), ube, today))
    }

    @Test fun `si hoy se pasa la racha es cero`() {
        val today = LocalDate.of(2026, 12, 8)
        assertEquals(0, ProgressCalculator.currentStreak(goal(), mapOf(today to 2.5), today))
    }

    @Test fun `la racha no cuenta dias anteriores al objetivo`() {
        assertEquals(3, ProgressCalculator.currentStreak(goal(), emptyMap(), LocalDate.of(2026, 12, 3)))
    }

    @Test fun `en abstinencia cualquier consumo rompe la racha`() {
        val today = LocalDate.of(2026, 12, 4)
        val g = goal(GoalMode.ABSTAIN, 0.0)
        assertEquals(1, ProgressCalculator.currentStreak(g, mapOf(LocalDate.of(2026, 12, 3) to 0.8), today))
    }

    @Test fun `horas sin beber desde el ultimo consumo`() {
        val s = Instant.parse("2026-12-01T05:00:00Z")
        val last = Instant.parse("2026-12-07T20:00:00Z")
        val now = Instant.parse("2026-12-08T20:00:00Z")
        assertEquals(24.0, ProgressCalculator.hoursSober(last, s, now), 1e-9)
        assertEquals(183.0, ProgressCalculator.hoursSober(null, s, now), 1e-9)
    }

    @Test fun `estado del dia segun el limite`() {
        val g = goal(limit = 4.0)
        assertEquals(DayStatus.CLEAR, DayStatusResolver.resolve(g, 0.0))
        assertEquals(DayStatus.ON_TRACK, DayStatusResolver.resolve(g, 1.5))
        assertEquals(DayStatus.NEAR_LIMIT, DayStatusResolver.resolve(g, 3.0))
        assertEquals(DayStatus.OVER_LIMIT, DayStatusResolver.resolve(g, 4.1))
        assertEquals(DayStatus.OVER_LIMIT, DayStatusResolver.resolve(goal(GoalMode.ABSTAIN, 0.0), 0.8))
    }
}
