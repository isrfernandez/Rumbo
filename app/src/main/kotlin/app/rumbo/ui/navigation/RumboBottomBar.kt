package app.rumbo.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.rumbo.R
import app.rumbo.ui.theme.ElectricBright
import app.rumbo.ui.theme.ElectricGradient
import app.rumbo.ui.theme.Glow
import app.rumbo.ui.theme.Iris
import app.rumbo.ui.theme.halo
import app.rumbo.ui.theme.rememberBreath

/**
 * Barra inferior con el botón de micrófono en el centro, elevado y al alcance del pulgar.
 */
@Composable
fun RumboBottomBar(
    currentRoute: String?,
    onNavigate: (Destination) -> Unit,
    onMicClick: () -> Unit,
) {
    Box(contentAlignment = Alignment.TopCenter) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(76.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Destination.bottomBarLeft.forEach { BarItem(it, currentRoute == it.route, onNavigate) }
                Spacer(Modifier.width(80.dp))
                Destination.bottomBarRight.forEach { BarItem(it, currentRoute == it.route, onNavigate) }
            }
        }
        // Dos ondas de luz que salen del micrófono, desfasadas, para invitar a hablar.
        val pulse = rememberInfiniteTransition(label = "micPulse")
        val wave by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(2200, easing = LinearEasing)), label = "wave")
        listOf(0f, 0.5f).forEach { delay ->
            Box(
                Modifier
                    .offset(y = (-28).dp)
                    .size(76.dp)
                    .graphicsLayer {
                        val p = (wave + delay) % 1f
                        scaleX = 1f + 0.7f * p
                        scaleY = 1f + 0.7f * p
                        alpha = 0.55f * (1f - p)
                    }
                    .border(2.dp, Brush.sweepGradient(listOf(Glow, ElectricBright, Iris, Glow)), CircleShape),
            )
        }
        val breath = rememberBreath(periodMillis = 2200, label = "micHalo")
        FloatingActionButton(
            onClick = onMicClick,
            shape = CircleShape,
            containerColor = Color.Transparent,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            modifier = Modifier
                .offset(y = (-28).dp)
                .size(76.dp)
                .halo(Glow.copy(alpha = 0.8f), radius = 22.dp, intensity = { 0.5f + 0.5f * breath() }),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(ElectricGradient, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mic),
                    contentDescription = "Hablar con el asistente",
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

@Composable
private fun BarItem(destination: Destination, selected: Boolean, onNavigate: (Destination) -> Unit) {
    val colors = MaterialTheme.colorScheme
    // El indicador activo se enciende: píldora en degradado con halo y el icono crece un poco.
    val on by animateFloatAsState(
        if (selected) 1f else 0f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "tabOn",
    )
    val labelColor by animateColorAsState(if (selected) colors.primary else colors.onSurfaceVariant, label = "tabLabel")
    val iconColor by animateColorAsState(if (selected) Color.White else colors.onSurfaceVariant, label = "tabIcon")
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(width = 68.dp, height = 60.dp)
            .selectable(selected = selected, role = Role.Tab, onClick = { onNavigate(destination) }),
    ) {
        Box(Modifier.size(width = 52.dp, height = 30.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .matchParentSize()
                    .halo(Glow.copy(alpha = 0.6f), radius = 10.dp, cornerRadius = 15.dp, intensity = { on })
                    .graphicsLayer {
                        alpha = on.coerceIn(0f, 1f)
                        scaleX = 0.6f + 0.4f * on
                    }
                    .background(ElectricGradient, RoundedCornerShape(15.dp)),
            )
            Icon(
                painterResource(destination.icon),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.graphicsLayer {
                    scaleX = 1f + 0.12f * on
                    scaleY = 1f + 0.12f * on
                },
            )
        }
        Text(
            destination.label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
