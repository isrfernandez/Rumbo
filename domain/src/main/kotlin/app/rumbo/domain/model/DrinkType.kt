package app.rumbo.domain.model

/**
 * Una bebida del catálogo con su ración concreta (p. ej. "Caña de cerveza, 200 ml, 5 %").
 * El catálogo viene precargado y el usuario puede editarlo.
 */
data class DrinkType(
    val id: Long = 0,
    val name: String,
    val category: DrinkCategory,
    /** Nombre corto de la ración: "caña", "tercio", "copa", "chupito"... */
    val servingName: String,
    val volumeMl: Int,
    /** Graduación alcohólica en % vol. */
    val abvPercent: Double,
    /** Precio medio de la ración en euros. */
    val price: Double,
    /** Calorías aproximadas por ración. */
    val kcal: Int,
    /** Se muestra en los botones de registro rápido de la Home. */
    val isQuickAdd: Boolean = false,
    val sortOrder: Int = 0,
    /** Las bebidas archivadas no se ofrecen, pero se conservan para el histórico. */
    val isArchived: Boolean = false,
)
