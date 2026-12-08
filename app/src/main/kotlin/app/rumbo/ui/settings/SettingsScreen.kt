package app.rumbo.ui.settings

import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.rumbo.R
import app.rumbo.ui.components.ComingSoon

@Composable
fun SettingsScreen() {
    ComingSoon(
        title = "Ajustes",
        message = "Aquí podrás cambiar tu objetivo, editar el catálogo de bebidas y configurar los avisos. Llega en los pasos 2 y 4.",
        icon = R.drawable.ic_tune,
        modifier = Modifier.statusBarsPadding(),
    )
}
