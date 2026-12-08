package app.rumbo.ui.components

import java.text.NumberFormat
import java.util.Locale

private val Spanish: Locale = Locale.forLanguageTag("es-ES")

/** 1.5 -> "1,5"; 2.0 -> "2". */
fun Double.formatUbe(): String = NumberFormat.getNumberInstance(Spanish).apply {
    maximumFractionDigits = 1
    minimumFractionDigits = 0
}.format(this)

/** 42.0 -> "42 €"; 12.5 -> "12,50 €". */
fun Double.formatEuros(): String = NumberFormat.getCurrencyInstance(Spanish).apply {
    if (this@formatEuros % 1.0 == 0.0) maximumFractionDigits = 0
}.format(this)

/** 1850 -> "1.850". */
fun Int.formatThousands(): String = NumberFormat.getIntegerInstance(Spanish).format(this)
