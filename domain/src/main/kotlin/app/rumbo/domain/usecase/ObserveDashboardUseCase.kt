package app.rumbo.domain.usecase

import app.rumbo.domain.calc.DayStatusResolver
import app.rumbo.domain.calc.DrinkingDay
import app.rumbo.domain.calc.ProgressCalculator
import app.rumbo.domain.calc.Totals
import app.rumbo.domain.calc.totalsByDay
import app.rumbo.domain.model.Dashboard
import app.rumbo.domain.repository.ConsumptionRepository
import app.rumbo.domain.repository.GoalRepository
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

/**
 * Resumen en vivo para la pantalla Hoy. Emite `null` mientras no haya objetivo (onboarding pendiente).
 * Se recalcula con cada consumo y una vez por minuto, para que el cambio de día y las horas
 * sin beber avancen solos.
 */
class ObserveDashboardUseCase @Inject constructor(
    private val goals: GoalRepository,
    private val consumptions: ConsumptionRepository,
    private val clock: Clock,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Dashboard?> = goals.observeActive().flatMapLatest { goal ->
        if (goal == null) return@flatMapLatest flowOf(null)
        val day = DrinkingDay(clock.zone)
        val start = day.startOf(goal.startDate)
        combine(
            consumptions.observeBetween(start, FAR_FUTURE),
            ticker(),
        ) { list, _ ->
            val now = clock.instant()
            val today = day.dateOf(now)
            val byDay = list.totalsByDay(day)
            val ubeByDay = byDay.mapValues { it.value.ube }
            val total = Totals.of(list)
            val elapsed = ProgressCalculator.elapsedDays(start, now)
            val todayTotals = byDay[today] ?: Totals.ZERO
            val weekStart = today.minusDays(6)
            val week = byDay.filterKeys { !it.isBefore(weekStart) }.values.fold(Totals.ZERO, Totals::plus)
            val lastAlcoholic = list.filter { it.abvPercent > 0 }.maxOfOrNull { it.consumedAt }
            Dashboard(
                goal = goal,
                today = todayTotals,
                week = week,
                status = DayStatusResolver.resolve(goal, todayTotals.ube),
                currentStreak = ProgressCalculator.currentStreak(goal, ubeByDay, today),
                bestStreak = ProgressCalculator.bestStreak(goal, ubeByDay, today),
                savedEuros = ProgressCalculator.savings(goal, elapsed, total.spend),
                avoidedKcal = ProgressCalculator.avoidedKcal(goal, elapsed, total.kcal),
                hoursSober = ProgressCalculator.hoursSober(lastAlcoholic, start, now),
            )
        }
    }

    private fun ticker(): Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(TICK_MILLIS)
        }
    }

    private companion object {
        const val TICK_MILLIS = 60_000L

        // Instant.MAX no cabe en milisegundos (Room guarda epoch millis).
        val FAR_FUTURE: Instant = Instant.ofEpochMilli(Long.MAX_VALUE)
    }
}
