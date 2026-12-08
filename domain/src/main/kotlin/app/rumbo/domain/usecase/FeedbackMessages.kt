package app.rumbo.domain.usecase

import app.rumbo.domain.model.DayStatus
import java.text.NumberFormat
import java.util.Locale

/**
 * Mensajes empáticos y sin juicio. Los usa la UI tras registrar y, en el paso 3, el asistente de voz.
 */
object FeedbackMessages {
    private val spanish: Locale = Locale.forLanguageTag("es-ES")

    fun afterLog(result: LogResult): String {
        val drink = result.drink.name.replaceFirstChar { it.lowercase(spanish) }
        val what = if (result.quantity == 1.0) "Anotada: $drink." else "Anotadas ${fmt(result.quantity)} × $drink."
        val today = "Llevas ${fmt(result.todayUbe)} UBE hoy"
        return when (result.status) {
            DayStatus.CLEAR, DayStatus.ON_TRACK -> "$what $today, dentro de tu objetivo."
            DayStatus.NEAR_LIMIT -> "$what $today de ${fmt(result.dailyLimitUbe)}. ¿Y si la siguiente es sin alcohol?"
            DayStatus.OVER_LIMIT -> "$what $today. Hoy te has pasado, pero mañana es otro día y aquí sigo."
        }
    }

    private fun fmt(value: Double): String = NumberFormat.getNumberInstance(spanish).apply {
        maximumFractionDigits = 1
    }.format(value)
}
