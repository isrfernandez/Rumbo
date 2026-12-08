package app.rumbo.domain.calc

import app.rumbo.domain.model.Consumption
import app.rumbo.domain.model.DrinkType

/** Fórmulas base. Densidad del etanol: 0,8 g/ml. En España, 1 UBE = 10 g de alcohol puro. */
object AlcoholMath {
    const val ETHANOL_DENSITY_G_PER_ML = 0.8
    const val GRAMS_PER_UBE = 10.0

    /** Gramos de alcohol puro: `ml × graduación × 0,8 / 100`. */
    fun grams(volumeMl: Double, abvPercent: Double): Double =
        volumeMl * abvPercent * ETHANOL_DENSITY_G_PER_ML / 100.0

    fun ube(grams: Double): Double = grams / GRAMS_PER_UBE

    fun grams(drink: DrinkType, quantity: Double = 1.0): Double =
        grams(drink.volumeMl * quantity, drink.abvPercent)

    fun ube(drink: DrinkType, quantity: Double = 1.0): Double = ube(grams(drink, quantity))
}

val Consumption.totalMl: Double get() = volumeMl * quantity
val Consumption.grams: Double get() = AlcoholMath.grams(totalMl, abvPercent)
val Consumption.ube: Double get() = AlcoholMath.ube(grams)
val Consumption.spend: Double get() = price * quantity
val Consumption.totalKcal: Double get() = kcal * quantity
