package app.rumbo.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * Efectos visuales de Rumbo: halos, degradados que fluyen y orbes de luz.
 * Todo se dibuja con Compose puro (degradados radiales y capas con alfa), sin
 * BlurMaskFilter ni sombras de color, para que se vea igual desde Android 8.
 * Las animaciones infinitas respetan el ajuste "Quitar animaciones" del sistema.
 */

/**
 * Halo luminoso alrededor del elemento. Se dibuja por fuera de sus límites, así que
 * el padre no debe recortar (clip) ese espacio.
 *
 * @param radius cuánto se extiende la luz más allá del borde.
 * @param cornerRadius esquinas del elemento; `null` = círculo.
 * @param intensity 0..1, para encender o hacer latir el halo.
 */
fun Modifier.halo(
    color: Color,
    radius: Dp = 18.dp,
    cornerRadius: Dp? = null,
    intensity: () -> Float = { 1f },
): Modifier = drawBehind {
    val strength = intensity().coerceIn(0f, 1f)
    if (strength <= 0f) return@drawBehind
    val spread = radius.toPx()
    if (cornerRadius == null) {
        val inner = size.minDimension / 2f
        val outer = inner + spread
        drawCircle(
            brush = Brush.radialGradient(
                0f to color.copy(alpha = color.alpha * 0.55f * strength),
                (inner / outer) to color.copy(alpha = color.alpha * 0.45f * strength),
                1f to Color.Transparent,
                center = center,
                radius = outer,
            ),
            radius = outer,
        )
    } else {
        // Capas concéntricas con alfa decreciente: un "blur" barato y compatible.
        val layers = 7
        val corner = cornerRadius.toPx()
        for (i in layers downTo 1) {
            val grow = spread * i / layers
            val fade = 1f - (i - 1f) / layers
            drawRoundRect(
                color = color.copy(alpha = color.alpha * 0.11f * fade * fade * strength),
                topLeft = Offset(-grow, -grow),
                size = Size(size.width + grow * 2, size.height + grow * 2),
                cornerRadius = CornerRadius(corner + grow),
            )
        }
    }
}

/**
 * Fondo en degradado que se desplaza despacio, como luz sobre plumas de pavo real.
 * El estado se lee solo al dibujar, así que no provoca recomposiciones.
 */
@Composable
fun Modifier.flowingGradient(
    colors: List<Color> = HeroColors,
    durationMillis: Int = 9000,
): Modifier {
    val flow = rememberInfiniteTransition(label = "flow")
    val t by flow.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "flowT",
    )
    return drawBehind {
        val w = size.width
        val h = size.height
        val shift = w * 0.6f * t
        drawRect(
            Brush.linearGradient(
                colors = colors,
                start = Offset(-w * 0.3f + shift, -h * 0.2f),
                end = Offset(w * 0.9f + shift, h * 1.1f),
            ),
        )
    }
}

/**
 * Orbes de luz difusa que orbitan despacio. Pensado para ir detrás del contenido de
 * una cabecera: `AuroraOrbs(Modifier.matchParentSize())`.
 */
@Composable
fun AuroraOrbs(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(Glow, Iris, ElectricBright),
    periodMillis: Int = 14000,
) {
    val orbit = rememberInfiniteTransition(label = "aurora")
    val phase by orbit.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(periodMillis, easing = LinearEasing)),
        label = "auroraPhase",
    )
    Canvas(modifier) {
        val anchors = listOf(Offset(0.85f, 0.08f), Offset(0.1f, 0.78f), Offset(0.55f, 0.45f))
        val radii = listOf(0.55f, 0.48f, 0.38f)
        val alphas = listOf(0.30f, 0.26f, 0.16f)
        colors.forEachIndexed { i, color ->
            val a = anchors[i % anchors.size]
            val p = phase + i * 2.1f
            val c = Offset(
                x = size.width * a.x + size.width * 0.06f * cos(p),
                y = size.height * a.y + size.height * 0.05f * sin(p * 1.3f),
            )
            val r = size.minDimension * radii[i % radii.size]
            drawCircle(
                brush = Brush.radialGradient(
                    0f to color.copy(alpha = alphas[i % alphas.size]),
                    1f to Color.Transparent,
                    center = c,
                    radius = r,
                ),
                radius = r,
                center = c,
            )
        }
    }
}

/** Valor 0..1 que sube y baja suavemente: para halos que "respiran". */
@Composable
fun rememberBreath(periodMillis: Int = 2400, label: String = "breath"): () -> Float {
    val breath = rememberInfiniteTransition(label = label)
    val v = breath.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMillis, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "${label}Value",
    )
    return remember(v) { { v.value } }
}
