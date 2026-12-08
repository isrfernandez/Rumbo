package app.rumbo.domain.model

import java.time.Instant

/**
 * Un consumo registrado. Guarda una copia de volumen, graduación, precio y calorías
 * en el momento del registro, para que editar el catálogo no altere el histórico.
 */
data class Consumption(
    val id: Long = 0,
    val drinkTypeId: Long,
    val quantity: Double,
    val volumeMl: Int,
    val abvPercent: Double,
    val price: Double,
    val kcal: Int,
    val consumedAt: Instant,
    val source: ConsumptionSource = ConsumptionSource.MANUAL,
    val note: String? = null,
)

enum class ConsumptionSource {
    MANUAL,
    QUICK_ADD,
    VOICE,
}
