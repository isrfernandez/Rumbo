package app.rumbo.domain.calc

import app.rumbo.domain.model.DrinkType

/** Consumo habitual de partida, calculado a partir de las raciones semanales que indica el usuario. */
data class Baseline(
    val weeklyUbe: Double,
    val weeklySpend: Double,
    val weeklyKcal: Int,
)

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
     * Límite diario sugerido para la primera etapa de reducción: un 25 % menos que la media
     * diaria actual, redondeado a medias UBE y nunca por debajo de 1 UBE.
     */
    fun suggestedDailyLimit(baseline: Baseline): Double {
        val target = baseline.weeklyUbe / 7.0 * 0.75
        return (Math.round(target * 2) / 2.0).coerceAtLeast(1.0)
    }
}
