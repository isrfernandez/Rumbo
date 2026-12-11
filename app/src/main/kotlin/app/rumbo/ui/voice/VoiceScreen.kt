package app.rumbo.ui.voice

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.rumbo.R
import app.rumbo.ui.theme.AuroraOrbs
import app.rumbo.ui.theme.ElectricBright
import app.rumbo.ui.theme.ElectricGradient
import app.rumbo.ui.theme.Frost
import app.rumbo.ui.theme.Glow
import app.rumbo.ui.theme.Iris
import app.rumbo.ui.theme.Midnight
import app.rumbo.ui.theme.PeacockDeep
import app.rumbo.ui.theme.flowingGradient
import app.rumbo.ui.theme.halo
import app.rumbo.ui.theme.rememberBreath

/**
 * Pantalla del acompañante por voz. En el paso 1 es solo la maqueta;
 * el reconocimiento de voz, el parser y las respuestas habladas llegan en el paso 3.
 */
@Composable
fun VoiceScreen(onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .flowingGradient(listOf(Midnight, Color(0xFF0A1A5C), PeacockDeep), durationMillis = 12000),
    ) {
        AuroraOrbs(Modifier.matchParentSize(), periodMillis = 18000)
        VoiceContent(onClose)
    }
}

@Composable
private fun VoiceContent(onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
    ) {
        FilledIconButton(
            onClick = onClose,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White),
            modifier = Modifier.size(48.dp),
        ) {
            Icon(painterResource(R.drawable.ic_close), contentDescription = "Cerrar")
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 76.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Cuéntame, te escucho", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(
                "Prueba con «Añade una cerveza» o «¿Cómo voy hoy?»",
                style = MaterialTheme.typography.bodyLarge,
                color = Frost,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "El asistente de voz llegará en el paso 3 del plan.",
                style = MaterialTheme.typography.bodyMedium,
                color = Frost,
                textAlign = TextAlign.Center,
            )
            ListeningOrb { /* Paso 3: empezar a escuchar */ }
        }
    }
}

/** Botón grande del micrófono: núcleo en degradado, halo que respira y ondas de luz. */
@Composable
private fun ListeningOrb(onClick: () -> Unit) {
    val breath = rememberBreath(periodMillis = 2600, label = "orb")
    val waves = rememberInfiniteTransition(label = "orbWaves")
    val wave by waves.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "orbWave")
    Box(Modifier.size(180.dp), contentAlignment = Alignment.Center) {
        listOf(0f, 1f / 3, 2f / 3).forEach { delay ->
            Box(
                Modifier
                    .size(104.dp)
                    .graphicsLayer {
                        val p = (wave + delay) % 1f
                        scaleX = 1f + 0.7f * p
                        scaleY = 1f + 0.7f * p
                        alpha = 0.6f * (1f - p)
                    }
                    .border(2.dp, Brush.sweepGradient(listOf(Glow, ElectricBright, Iris, Glow)), CircleShape),
            )
        }
        FilledIconButton(
            onClick = onClick,
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Transparent, contentColor = Color.White),
            modifier = Modifier
                .size(104.dp)
                .halo(Glow.copy(alpha = 0.8f), radius = 34.dp, intensity = { 0.45f + 0.55f * breath() }),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(ElectricGradient, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_mic), contentDescription = "Empezar a escuchar", modifier = Modifier.size(40.dp))
            }
        }
    }
}
