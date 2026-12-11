package app.rumbo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Electric,
    onPrimary = Paper,
    primaryContainer = ElectricMist,
    onPrimaryContainer = Midnight,
    secondary = Peacock,
    onSecondary = Paper,
    secondaryContainer = PeacockMist,
    onSecondaryContainer = PeacockDeep,
    tertiary = Iris,
    onTertiary = Paper,
    background = Mist,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = MistTrack,
    onSurfaceVariant = InkSoft,
    surfaceContainer = Paper,
    surfaceContainerHigh = Paper,
    surfaceContainerLow = Paper,
    outline = InkSoft,
    outlineVariant = MistTrack,
    error = Warning,
)

private val DarkColors = darkColorScheme(
    primary = ElectricSoft,
    onPrimary = Midnight,
    primaryContainer = ElectricDeep,
    onPrimaryContainer = ElectricMist,
    secondary = Glow,
    onSecondary = Midnight,
    secondaryContainer = PeacockDeep,
    onSecondaryContainer = PeacockMist,
    tertiary = Color(0xFFB4A3FF),
    onTertiary = Midnight,
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightInkSoft,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerLow = NightSurface,
    outline = NightInkSoft,
    outlineVariant = NightSurfaceHigh,
    error = NearLimit,
)

/** true cuando Rumbo pinta en modo oscuro (para paletas que no viven en el ColorScheme). */
val LocalRumboDark = staticCompositionLocalOf { false }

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
    CompositionLocalProvider(LocalRumboDark provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = RumboTypography,
            shapes = RumboShapes,
            content = content,
        )
    }
}
