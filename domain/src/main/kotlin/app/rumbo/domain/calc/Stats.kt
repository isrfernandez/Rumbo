package app.rumbo.domain.calc

import app.rumbo.domain.model.Consumption
import java.time.LocalDate

/** Totales de un conjunto de consumos. `count` es el número de registros, no de raciones. */
data class Totals(
    val count: Int = 0,
    val ml: Double = 0.0,
    val grams: Double = 0.0,
    val ube: Double = 0.0,
    val spend: Double = 0.0,
    val kcal: Double = 0.0,
) {
    operator fun plus(other: Totals) = Totals(
        count + other.count, ml + other.ml, grams + other.grams,
        ube + other.ube, spend + other.spend, kcal + other.kcal,
    )

    companion object {
        val ZERO = Totals()

        fun of(consumptions: Iterable<Consumption>): Totals = consumptions.fold(ZERO) { acc, c ->
            acc + Totals(1, c.totalMl, c.grams, c.ube, c.spend, c.totalKcal)
        }
    }
}

/** Agrupa consumos por día de consumo. */
fun Iterable<Consumption>.totalsByDay(day: DrinkingDay): Map<LocalDate, Totals> =
    groupBy { day.dateOf(it.consumedAt) }.mapValues { (_, list) -> Totals.of(list) }
