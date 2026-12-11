package app.rumbo.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.rumbo.R
import app.rumbo.domain.model.DrinkCategory
import app.rumbo.domain.model.DrinkType

/** Colores por tipo de bebida: fondo suave, color del icono y tinta del texto. */
data class DrinkPalette(val container: Color, val accent: Color, val ink: Color)

// Todas las bebidas viven en la familia fría de la marca (cian, añil, frambuesa,
// violeta, verde agua) para distinguirse entre sí sin volver a los tonos cerveza.
private val Beer = DrinkPalette(Color(0xFFE0F7FF), Color(0xFF0E7490), Color(0xFF0B4A5E))
private val BeerBottle = DrinkPalette(Color(0xFFE3E9FF), Color(0xFF3D5AFE), Color(0xFF1A2A8A))
private val Wine = DrinkPalette(Color(0xFFFCE4F1), Color(0xFFBE185D), Color(0xFF6E0F3A))
private val Spirits = DrinkPalette(Color(0xFFEDE7FF), Color(0xFF7C3AED), Color(0xFF3B1A86))
private val Cider = DrinkPalette(Color(0xFFDDF7EE), Color(0xFF0B8A69), Color(0xFF0B4F3D))
private val Other = DrinkPalette(Color(0xFFE6ECF8), Color(0xFF1F4FE0), Color(0xFF0B1433))

private val BeerNight = DrinkPalette(Color(0xFF0B2E3A), Color(0xFF22B8DC), Color(0xFFBFF3FF))
private val BeerBottleNight = DrinkPalette(Color(0xFF15204F), Color(0xFF5B78FF), Color(0xFFD5DEFF))
private val WineNight = DrinkPalette(Color(0xFF3A0F27), Color(0xFFE0457F), Color(0xFFFFD3E6))
private val SpiritsNight = DrinkPalette(Color(0xFF241552), Color(0xFF9871FF), Color(0xFFE2D8FF))
private val CiderNight = DrinkPalette(Color(0xFF0A3329), Color(0xFF1FB88E), Color(0xFFC6F5E5))
private val OtherNight = DrinkPalette(Color(0xFF16224A), Color(0xFF3D6BFF), Color(0xFFE7ECFA))

@Composable
@ReadOnlyComposable
fun DrinkType.palette(): DrinkPalette {
    val night = LocalRumboDark.current
    return when (category) {
        DrinkCategory.BEER -> if (servingName == "caña") (if (night) BeerNight else Beer) else (if (night) BeerBottleNight else BeerBottle)
        DrinkCategory.WINE -> if (night) WineNight else Wine
        DrinkCategory.SPIRITS -> if (night) SpiritsNight else Spirits
        DrinkCategory.CIDER -> if (night) CiderNight else Cider
        DrinkCategory.OTHER -> if (night) OtherNight else Other
    }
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

/** Tonos de la cabecera de Hoy: medianoche → azul eléctrico → pavo real. */
val HeroColors = listOf(Midnight, ElectricDeep, Peacock)

/** Degradado estático de la cabecera (las pantallas animadas usan [flowingGradient]). */
val HeroGradient = Brush.linearGradient(HeroColors)

/** Degradado del botón del micrófono y de los indicadores activos. */
val ElectricGradient = Brush.linearGradient(listOf(ElectricBright, Peacock))
