package app.rumbo.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.rumbo.R
import app.rumbo.domain.model.DrinkCategory
import app.rumbo.domain.model.DrinkType

/** Colores por tipo de bebida: fondo suave, color del icono y tinta del texto. */
data class DrinkPalette(val container: Color, val accent: Color, val ink: Color)

private val Beer = DrinkPalette(Color(0xFFFFF1DC), Color(0xFFE8902A), Color(0xFF6B4310))
private val BeerBottle = DrinkPalette(Color(0xFFFFE7D6), Color(0xFFE0632E), Color(0xFF8A3B12))
private val Wine = DrinkPalette(Color(0xFFFBE4EC), Color(0xFFA3214F), Color(0xFF6E1434))
private val Spirits = DrinkPalette(Color(0xFFE9E4FF), Color(0xFF6D4AE0), Color(0xFF3F2A8C))
private val Cider = DrinkPalette(Color(0xFFE3F6E5), Color(0xFF2F9E44), Color(0xFF1E5C2A))
private val Other = DrinkPalette(Color(0xFFE2EAE8), Color(0xFF0B6B60), Color(0xFF0B3F3A))

fun DrinkType.palette(): DrinkPalette = when (category) {
    DrinkCategory.BEER -> if (servingName == "caña") Beer else BeerBottle
    DrinkCategory.WINE -> Wine
    DrinkCategory.SPIRITS -> Spirits
    DrinkCategory.CIDER -> Cider
    DrinkCategory.OTHER -> Other
}

@DrawableRes
fun DrinkType.icon(): Int = when (category) {
    DrinkCategory.BEER -> if (servingName == "caña" || servingName == "pinta") R.drawable.ic_drink_beer else R.drawable.ic_drink_bottle
    DrinkCategory.WINE -> R.drawable.ic_drink_wine
    DrinkCategory.SPIRITS -> if (servingName == "chupito") R.drawable.ic_drink_shot else R.drawable.ic_drink_cocktail
    DrinkCategory.CIDER -> R.drawable.ic_drink_bottle
    DrinkCategory.OTHER -> R.drawable.ic_drink_cocktail
}

/** Etiqueta corta para los botones de registro rápido. */
fun DrinkType.shortLabel(): String = when {
    category == DrinkCategory.WINE -> "Vino"
    category == DrinkCategory.CIDER -> "Sidra"
    else -> servingName.replaceFirstChar { it.titlecase() }
}

/** Degradado de la cabecera de Hoy. */
val HeroGradient = Brush.linearGradient(listOf(PetrolDeep, Petrol, Color(0xFF13897A)))
