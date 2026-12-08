package app.rumbo.data.local.seed

import app.rumbo.data.local.entity.DrinkTypeEntity
import app.rumbo.domain.model.DrinkCategory

/**
 * Catálogo inicial. Volúmenes y graduaciones habituales en España; precios y calorías orientativos
 * (el usuario los ajusta en Ajustes). Calorías: alcohol (7 kcal/g) más hidratos y refresco aproximados.
 */
internal object DefaultCatalog {
    val drinks: List<DrinkTypeEntity> = listOf(
        drink("Caña de cerveza", DrinkCategory.BEER, "caña", 200, 5.0, 2.00, 85, quick = true, order = 0),
        drink("Tercio de cerveza", DrinkCategory.BEER, "tercio", 330, 5.0, 2.50, 140, quick = true, order = 1),
        drink("Pinta de cerveza", DrinkCategory.BEER, "pinta", 500, 5.0, 4.00, 215, order = 2),
        drink("Cerveza sin alcohol", DrinkCategory.BEER, "tercio", 330, 0.0, 2.50, 70, order = 3),
        drink("Copa de vino tinto", DrinkCategory.WINE, "copa", 150, 13.0, 3.00, 125, quick = true, order = 10),
        drink("Copa de vino blanco", DrinkCategory.WINE, "copa", 150, 12.0, 3.00, 120, order = 11),
        drink("Copa de cava", DrinkCategory.WINE, "copa", 120, 11.5, 3.50, 95, order = 12),
        drink("Vermut", DrinkCategory.WINE, "vaso", 100, 15.0, 3.00, 150, order = 13),
        drink("Sidra", DrinkCategory.CIDER, "vaso", 330, 5.0, 3.00, 155, order = 20),
        drink("Chupito", DrinkCategory.SPIRITS, "chupito", 40, 40.0, 2.50, 90, order = 30),
        drink("Copa / combinado", DrinkCategory.SPIRITS, "copa", 60, 40.0, 8.00, 230, quick = true, order = 31),
        drink("Whisky solo", DrinkCategory.SPIRITS, "vaso", 40, 40.0, 5.00, 90, order = 32),
    )

    private fun drink(
        name: String,
        category: DrinkCategory,
        serving: String,
        ml: Int,
        abv: Double,
        price: Double,
        kcal: Int,
        quick: Boolean = false,
        order: Int,
    ) = DrinkTypeEntity(
        name = name,
        category = category,
        servingName = serving,
        volumeMl = ml,
        abvPercent = abv,
        price = price,
        kcal = kcal,
        isQuickAdd = quick,
        sortOrder = order,
        isArchived = false,
    )
}
