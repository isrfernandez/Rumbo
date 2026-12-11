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

    @Test fun `con consumo bajo el limite semanal sigue siendo un 25 por ciento menos`() {
        // 5 cañas/semana = 4 UBE y 10 €. El mínimo diario (1 UBE) supera su media,
        // pero el límite semanal queda en 3 UBE y el ahorro no es cero.
        val base = Baseline(4.0, 10.0, 425)
        assertEquals(true, BaselineCalculator.isLowBaseline(base))
        assertEquals(3.0, BaselineCalculator.weeklyLimit(base, 1.0), 0.0)
        assertEquals(2.5 * 30 / 7, BaselineCalculator.monthlySavings(base, 3.0), 1e-9)
    }

    @Test fun `el limite semanal sale del diario si es mas estricto`() {
        val base = Baseline(28.0, 70.0, 3000)
        assertEquals(14.0, BaselineCalculator.weeklyLimit(base, 2.0), 0.0)
        assertEquals(false, BaselineCalculator.isLowBaseline(base))
    }

    @Test fun `sugiere consultar al medico desde 4 UBE diarias de media`() {
        assertEquals(true, BaselineCalculator.suggestsMedicalAdvice(Baseline(28.0, 0.0, 0)))
        assertEquals(false, BaselineCalculator.suggestsMedicalAdvice(Baseline(27.5, 0.0, 0)))
    }

    @Test fun `el consumo diario se convierte en linea base semanal`() {
        // 2 cañas al día = 1,6 UBE/día -> 11,2 UBE, 28 € y 1.190 kcal a la semana.
        val base = BaselineCalculator.computeFromDaily(mapOf(caña to 2.0))
        assertEquals(11.2, base.weeklyUbe, 1e-9)
        assertEquals(28.0, base.weeklySpend, 1e-9)
        assertEquals(1190, base.weeklyKcal)
    }
}
