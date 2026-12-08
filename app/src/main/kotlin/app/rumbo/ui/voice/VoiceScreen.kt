package app.rumbo.ui.voice

import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.rumbo.R
import app.rumbo.ui.theme.Amber
import app.rumbo.ui.theme.Ink
import app.rumbo.ui.theme.Mint
import app.rumbo.ui.theme.PetrolDeep

/**
 * Pantalla del acompañante por voz. En el paso 1 es solo la maqueta;
 * el reconocimiento de voz, el parser y las respuestas habladas llegan en el paso 3.
 */
@Composable
fun VoiceScreen(onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PetrolDeep)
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
                color = Mint,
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
                color = Mint,
                textAlign = TextAlign.Center,
            )
            FilledIconButton(
                onClick = { /* Paso 3: empezar a escuchar */ },
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Amber, contentColor = Ink),
                modifier = Modifier.size(104.dp),
            ) {
                Icon(painterResource(R.drawable.ic_mic), contentDescription = "Empezar a escuchar", modifier = Modifier.size(40.dp))
            }
        }
    }
}
