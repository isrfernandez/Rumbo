package app.rumbo.domain.calc

import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.model.UserGoal
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max

/** Cálculos de progreso respecto a la línea base y al objetivo. Funciones puras. */
object ProgressCalculator {

    /** Pequeño margen para evitar que 2,0000001 UBE cuente como "pasarse" de 2. */
    private const val EPSILON = 1e-6

    /** Días transcurridos desde el inicio del objetivo, contando hoy como día parcial. */
    fun elapsedDays(start: Instant, now: Instant): Double =
        max(0.0, Duration.between(start, now).toMinutes() / (60.0 * 24.0))

    /** Ahorro estimado: lo que habrías gastado al ritmo de antes menos lo gastado. Nunca negativo. */
    fun savings(goal: UserGoal, elapsedDays: Double, actualSpend: Double): Double =
        max(0.0, goal.baselineWeeklySpend / 7.0 * elapsedDays - actualSpend)

    /** Calorías evitadas, con la misma lógica que el ahorro. */
    fun avoidedKcal(goal: UserGoal, elapsedDays: Double, actualKcal: Double): Double =
        max(0.0, goal.baselineWeeklyKcal / 7.0 * elapsedDays - actualKcal)

    /** Reducción porcentual del consumo semanal frente a la línea base (0..1, o negativa si sube). */
    fun reduction(goal: UserGoal, elapsedDays: Double, actualUbe: Double): Double {
        if (goal.baselineWeeklyUbe <= 0 || elapsedDays <= 0) return 0.0
        val expected = goal.baselineWeeklyUbe / 7.0 * elapsedDays
        return 1.0 - actualUbe / expected
    }

    /** ¿Ese día cumple el objetivo? En abstinencia, solo si no hubo consumo. */
    fun isDayOnTrack(goal: UserGoal, ube: Double): Boolean = when (goal.mode) {
        GoalMode.ABSTAIN -> ube <= EPSILON
        GoalMode.REDUCE -> ube <= goal.dailyLimitUbe + EPSILON
    }

    /**
     * Racha actual: días seguidos cumpliendo el objetivo hasta hoy.
     * Hoy cuenta si de momento se cumple; si hoy ya no se cumple, la racha es 0.
     * Solo cuentan días desde el inicio del objetivo.
     */
    fun currentStreak(goal: UserGoal, ubeByDay: Map<LocalDate, Double>, today: LocalDate): Int {
        var streak = 0
        var date = today
        while (!date.isBefore(goal.startDate)) {
            if (!isDayOnTrack(goal, ubeByDay[date] ?: 0.0)) break
            streak++
            date = date.minusDays(1)
        }
        return streak
    }

    /** Mejor racha desde el inicio del objetivo. */
    fun bestStreak(goal: UserGoal, ubeByDay: Map<LocalDate, Double>, today: LocalDate): Int {
        var best = 0
        var run = 0
        var date = goal.startDate
        while (!date.isAfter(today)) {
            if (isDayOnTrack(goal, ubeByDay[date] ?: 0.0)) {
                run++
                best = max(best, run)
            } else {
                run = 0
            }
            date = date.plusDays(1)
        }
        return best
    }

    /** Horas sin beber: desde el último consumo con alcohol, o desde el inicio si no hay ninguno. */
    fun hoursSober(lastAlcoholicAt: Instant?, start: Instant, now: Instant): Double {
        val from = lastAlcoholicAt?.takeIf { it.isAfter(start) } ?: start
        return max(0.0, ChronoUnit.MINUTES.between(from, now) / 60.0)
    }
}
