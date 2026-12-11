package app.rumbo.domain.calc

import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.model.UserGoal

/** Consumo habitual de partida, calculado a partir de las raciones semanales que indica el usuario. */
data class Baseline(
    val weeklyUbe: Double,
    val weeklySpend: Double,
    val weeklyKcal: Int,
)

/** Línea base guardada con el objetivo, para poder editarlo sin volver a contar las bebidas. */
val UserGoal.baseline: Baseline
    get() = Baseline(baselineWeeklyUbe, baselineWeeklySpend, baselineWeeklyKcal)

object BaselineCalculator {
    /** @param weeklyServings bebida del catálogo -> raciones por semana. */
    fun compute(weeklyServings: Map<DrinkType, Double>): Baseline {
        var ube = 0.0
        var spend = 0.0
        var kcal = 0.0
        weeklyServings.forEach { (drink, servings) ->
            ube += AlcoholMath.ube(drink, servings)
            spend += drink.price * servings
            kcal += drink.kcal * servings
        }
        return Baseline(ube, spend, kcal.toInt())
    }

    /**
     * Línea base a partir de un día normal: el usuario indica cuántas toma al día
     * y la base se guarda en semanas (× 7) para el resto de cálculos.
     *
     * @param dailyServings bebida del catálogo -> raciones en un día normal.
     */
    fun computeFromDaily(dailyServings: Map<DrinkType, Double>): Baseline =
        compute(dailyServings.mapValues { (_, servings) -> servings * 7 })

    /** Reducción de la primera etapa: un 25 % menos que el consumo de partida. */
    const val FIRST_STAGE_REDUCTION = 0.25

    /** Mínimo diario razonable (algo más de una caña) para no convertir la reducción en abstinencia. */
    const val MIN_DAILY_LIMIT = 1.0

    /**
     * Límite diario sugerido: un 25 % menos que la media diaria actual, redondeado a medias UBE
     * y nunca por debajo de [MIN_DAILY_LIMIT]. Con consumos bajos ese mínimo supera la media;
     * la reducción real la marca entonces el límite semanal ([weeklyLimit]).
     */
    fun suggestedDailyLimit(baseline: Baseline): Double {
        val target = baseline.weeklyUbe / 7.0 * (1 - FIRST_STAGE_REDUCTION)
        return roundHalf(target).coerceAtLeast(MIN_DAILY_LIMIT)
    }

    /** ¿El mínimo diario está por encima de lo que ya bebe de media? */
    fun isLowBaseline(baseline: Baseline): Boolean =
        baseline.weeklyUbe / 7.0 * (1 - FIRST_STAGE_REDUCTION) < MIN_DAILY_LIMIT

    /**
     * Límite semanal: el diario × 7, pero nunca por encima de un 25 % menos que la línea base,
     * para que reducir siempre signifique beber menos que antes.
     */
    fun weeklyLimit(baseline: Baseline, dailyLimit: Double): Double {
        val fromDaily = dailyLimit * 7
        if (baseline.weeklyUbe <= 0) return fromDaily
        return minOf(fromDaily, roundHalf(baseline.weeklyUbe * (1 - FIRST_STAGE_REDUCTION)).coerceAtLeast(0.5))
    }

    /** Ahorro mensual estimado si se cumple el límite semanal. */
    fun monthlySavings(baseline: Baseline, weeklyLimit: Double): Double {
        if (baseline.weeklyUbe <= 0) return 0.0
        val keptRatio = (weeklyLimit / baseline.weeklyUbe).coerceIn(0.0, 1.0)
        return baseline.weeklySpend * (1 - keptRatio) * 30.0 / 7.0
    }

    /**
     * Media diaria a partir de la cual cortar o reducir de golpe puede dar síntomas de abstinencia
     * y conviene consultarlo con un profesional (40 g de alcohol al día).
     */
    const val MEDICAL_ADVICE_DAILY_UBE = 4.0

    /** ¿Conviene sugerir, con calma, hablarlo con el médico antes de empezar? */
    fun suggestsMedicalAdvice(baseline: Baseline): Boolean =
        baseline.weeklyUbe / 7.0 >= MEDICAL_ADVICE_DAILY_UBE

    private fun roundHalf(value: Double): Double = Math.round(value * 2) / 2.0
}
