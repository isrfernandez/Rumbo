package app.rumbo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Petrol,
    onPrimary = Paper,
    primaryContainer = Mint,
    onPrimaryContainer = PetrolDeep,
    secondary = Amber,
    onSecondary = Ink,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = AmberInk,
    tertiary = PetrolDeep,
    onTertiary = Paper,
    background = Mist,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = MistTrack,
    onSurfaceVariant = InkSoft,
    surfaceContainer = Paper,
    surfaceContainerHigh = Paper,
    outline = InkSoft,
    outlineVariant = MistTrack,
    error = Warning,
)

private val DarkColors = darkColorScheme(
    primary = PetrolLight,
    onPrimary = PetrolDeep,
    primaryContainer = PetrolDark,
    onPrimaryContainer = Mint,
    secondary = Amber,
    onSecondary = Ink,
    secondaryContainer = AmberInk,
    onSecondaryContainer = AmberSoft,
    tertiary = Mint,
    onTertiary = PetrolDeep,
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightInkSoft,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    outline = NightInkSoft,
    outlineVariant = NightSurfaceHigh,
    error = Amber,
)

val RumboShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Tema de Rumbo. No usa color dinámico (Material You) a propósito: la identidad
 * visual y el contraste de la paleta forman parte de la experiencia.
 */
@Composable
fun RumboTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = RumboTypography,
        shapes = RumboShapes,
        content = content,
    )
}
