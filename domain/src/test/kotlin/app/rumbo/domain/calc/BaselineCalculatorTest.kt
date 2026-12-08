package app.rumbo.domain.calc

import app.rumbo.domain.model.DrinkCategory
import app.rumbo.domain.model.DrinkType
import org.junit.Assert.assertEquals
import org.junit.Test

class BaselineCalculatorTest {
    private val caña = DrinkType(1, "Caña", DrinkCategory.BEER, "caña", 200, 5.0, 2.0, 85)
    private val vino = DrinkType(2, "Vino", DrinkCategory.WINE, "copa", 150, 13.0, 3.0, 125)

    @Test fun `linea base suma UBE, gasto y calorias`() {
        val b = BaselineCalculator.compute(mapOf(caña to 10.0, vino to 5.0))
        assertEquals(8.0 + 7.8, b.weeklyUbe, 1e-9)
        assertEquals(35.0, b.weeklySpend, 1e-9)
        assertEquals(1475, b.weeklyKcal)
    }

    @Test fun `limite sugerido baja un 25 por ciento y redondea a medias UBE`() {
        // 28 UBE/semana = 4/día -> 3
        assertEquals(3.0, BaselineCalculator.suggestedDailyLimit(Baseline(28.0, 0.0, 0)), 0.0)
        // consumo bajo -> mínimo 1
        assertEquals(1.0, BaselineCalculator.suggestedDailyLimit(Baseline(3.0, 0.0, 0)), 0.0)
    }
}
