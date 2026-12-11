package app.rumbo.ui.navigation

import androidx.annotation.DrawableRes
import app.rumbo.R

/** Rutas de la app. Las cuatro primeras van en la barra inferior; Voz y Objetivo son pantallas completas. */
enum class Destination(val route: String, val label: String, @DrawableRes val icon: Int) {
    Home("hoy", "Hoy", R.drawable.ic_today),
    Progress("progreso", "Progreso", R.drawable.ic_chart),
    Rewards("logros", "Logros", R.drawable.ic_trophy),
    Settings("ajustes", "Ajustes", R.drawable.ic_tune),
    Voice("voz", "Asistente", R.drawable.ic_mic),
    /** Cambiar el objetivo desde Ajustes: el mismo asistente del primer arranque, a pantalla completa. */
    Goal("objetivo", "Objetivo", R.drawable.ic_tune),
    ;

    companion object {
        val bottomBarLeft = listOf(Home, Progress)
        val bottomBarRight = listOf(Rewards, Settings)
        val withBottomBar = setOf(Home.route, Progress.route, Rewards.route, Settings.route)
    }
}
