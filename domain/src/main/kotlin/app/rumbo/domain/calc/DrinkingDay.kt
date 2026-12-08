package app.rumbo.domain.calc

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Un "día de consumo" empieza a las [startHour] (6:00 por defecto), no a medianoche,
 * para que una noche de viernes no se reparta entre dos días.
 */
class DrinkingDay(
    private val zone: ZoneId,
    private val startHour: Int = DEFAULT_START_HOUR,
) {
    fun dateOf(instant: Instant): LocalDate =
        instant.atZone(zone).minusHours(startHour.toLong()).toLocalDate()

    fun startOf(date: LocalDate): Instant =
        ZonedDateTime.of(date.atStartOfDay(), zone).plusHours(startHour.toLong()).toInstant()

    fun endOf(date: LocalDate): Instant = startOf(date.plusDays(1))

    companion object {
        const val DEFAULT_START_HOUR = 6
    }
}
