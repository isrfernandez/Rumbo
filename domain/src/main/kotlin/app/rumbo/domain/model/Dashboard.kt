package app.rumbo.domain.model

import app.rumbo.domain.calc.Totals

/** Todo lo que necesita la pantalla Hoy, ya calculado. */
data class Dashboard(
    val goal: UserGoal,
    val today: Totals,
    val week: Totals,
    val status: DayStatus,
    val currentStreak: Int,
    val bestStreak: Int,
    val savedEuros: Double,
    val avoidedKcal: Double,
    val hoursSober: Double,
) {
    /** Progreso del anillo: UBE de hoy sobre el límite (en abstinencia, 0 o 1). */
    val dayProgress: Float
        get() = when {
            goal.mode == GoalMode.ABSTAIN -> if (today.ube > 0) 1f else 0f
            goal.dailyLimitUbe <= 0 -> 0f
            else -> (today.ube / goal.dailyLimitUbe).toFloat()
        }

    val remainingUbe: Double get() = (goal.dailyLimitUbe - today.ube).coerceAtLeast(0.0)
}

enum class DayStatus {
    /** Sin consumo hoy. */
    CLEAR,
    /** Por debajo del 75 % del límite. */
    ON_TRACK,
    /** Entre el 75 % y el 100 % del límite. */
    NEAR_LIMIT,
    /** Límite superado (o cualquier consumo en abstinencia). */
    OVER_LIMIT,
}
