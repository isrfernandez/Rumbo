package app.rumbo.domain.model

import java.time.Instant

/** Hito desbloqueable: de salud, de ahorro o de racha. */
data class Milestone(
    val id: Long = 0,
    /** Clave estable, p. ej. "health_24h" o "savings_50". */
    val key: String,
    val type: MilestoneType,
    val title: String,
    val description: String,
    /** Umbral en la unidad del tipo: horas (salud), euros (ahorro) o días (racha). */
    val threshold: Double,
    val unlockedAt: Instant? = null,
) {
    val isUnlocked: Boolean get() = unlockedAt != null
}

enum class MilestoneType {
    HEALTH,
    SAVINGS,
    STREAK,
}
