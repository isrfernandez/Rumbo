package app.rumbo.domain.model

import java.time.LocalDate

/** Objetivo del usuario y su línea base de partida, configurados en el onboarding. */
data class UserGoal(
    val id: Long = 0,
    val mode: GoalMode,
    /** Límite diario en UBE (0 en abstinencia total). */
    val dailyLimitUbe: Double,
    /** Límite semanal en UBE (0 en abstinencia total). */
    val weeklyLimitUbe: Double,
    /** Consumo habitual antes de empezar, en UBE por semana. */
    val baselineWeeklyUbe: Double,
    /** Gasto habitual antes de empezar, en euros por semana. */
    val baselineWeeklySpend: Double,
    /** Calorías habituales por alcohol antes de empezar, por semana. */
    val baselineWeeklyKcal: Int,
    val startDate: LocalDate,
    /** Etapa actual cuando el modo es reducción gradual (empieza en 1). */
    val currentStage: Int = 1,
    val isActive: Boolean = true,
)

enum class GoalMode {
    /** Reducción gradual por etapas. */
    REDUCE,
    /** Abstinencia total. */
    ABSTAIN,
}
