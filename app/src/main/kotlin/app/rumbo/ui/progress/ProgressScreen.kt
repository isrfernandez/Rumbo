package app.rumbo.ui.progress

import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.rumbo.R
import app.rumbo.ui.components.ComingSoon

@Composable
fun ProgressScreen() {
    ComingSoon(
        title = "Tu progreso",
        message = "Aquí verás la evolución semanal y mensual, el reparto por tipo de bebida y tus franjas más difíciles. Llega en el paso 4.",
        icon = R.drawable.ic_chart,
        modifier = Modifier.statusBarsPadding(),
    )
}
