package app.rumbo.domain.calc

import app.rumbo.domain.model.DrinkCategory
import app.rumbo.domain.model.DrinkType
import org.junit.Assert.assertEquals
import org.junit.Test

class AlcoholMathTest {
    private fun drink(ml: Int, abv: Double) =
        DrinkType(name = "x", category = DrinkCategory.OTHER, servingName = "x", volumeMl = ml, abvPercent = abv, price = 0.0, kcal = 0)

    @Test fun `caña de 200 ml al 5 por ciento son 8 g y 0,8 UBE`() {
        assertEquals(8.0, AlcoholMath.grams(drink(200, 5.0)), 1e-9)
        assertEquals(0.8, AlcoholMath.ube(drink(200, 5.0)), 1e-9)
    }

    @Test fun `copa de vino de 150 ml al 13 por ciento son 15,6 g`() {
        assertEquals(15.6, AlcoholMath.grams(drink(150, 13.0)), 1e-9)
    }

    @Test fun `combinado de 60 ml al 40 por ciento son 1,92 UBE`() {
        assertEquals(1.92, AlcoholMath.ube(drink(60, 40.0)), 1e-9)
    }

    @Test fun `la cantidad multiplica`() {
        assertEquals(2.64, AlcoholMath.ube(drink(330, 5.0), quantity = 2.0), 1e-9)
    }

    @Test fun `sin alcohol son cero gramos`() {
        assertEquals(0.0, AlcoholMath.grams(drink(330, 0.0)), 0.0)
    }
}
