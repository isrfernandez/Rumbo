package app.rumbo.domain.calc

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class DrinkingDayTest {
    private val madrid = ZoneId.of("Europe/Madrid")
    private val day = DrinkingDay(madrid)

    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int = 0) =
        ZonedDateTime.of(y, m, d, h, min, 0, 0, madrid).toInstant()

    @Test fun `la 1 de la madrugada del sabado cuenta como viernes`() {
        assertEquals(LocalDate.of(2026, 12, 11), day.dateOf(at(2026, 12, 12, 1)))
    }

    @Test fun `a las 6 empieza el dia siguiente`() {
        assertEquals(LocalDate.of(2026, 12, 12), day.dateOf(at(2026, 12, 12, 6)))
    }

    @Test fun `inicio y fin de un dia`() {
        val date = LocalDate.of(2026, 12, 8)
        assertEquals(at(2026, 12, 8, 6), day.startOf(date))
        assertEquals(at(2026, 12, 9, 6), day.endOf(date))
    }
}
