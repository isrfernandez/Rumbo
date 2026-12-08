package app.rumbo.data.local.seed

import app.rumbo.data.local.entity.MilestoneEntity
import app.rumbo.domain.model.MilestoneType

/**
 * Hitos iniciales. Los de salud son orientativos y divulgativos, no un diagnóstico:
 * los tiempos reales varían según la persona y su consumo previo.
 */
internal object DefaultMilestones {
    val all: List<MilestoneEntity> = listOf(
        health("health_24h", 24.0, "Mejor hidratación", "Tu cuerpo recupera el equilibrio de líquidos y electrolitos."),
        health("health_72h", 72.0, "Ánimo más estable", "El sistema nervioso empieza a estabilizarse y baja la ansiedad de rebote."),
        health("health_7d", 24.0 * 7, "Sueño más reparador", "Más fases de sueño profundo y REM: te despiertas más descansado."),
        health("health_14d", 24.0 * 14, "Digestión y piel", "Se calma el estómago y la piel se ve más hidratada."),
        health("health_30d", 24.0 * 30, "Mejora de la función hepática", "La grasa del hígado puede empezar a reducirse de forma notable."),
        health("health_90d", 24.0 * 90, "Nuevo punto de partida", "Mejoran la tensión arterial, la energía y la concentración."),
        savings("savings_10", 10.0, "Primeros 10 €", "Un café y un desayuno a tu salud."),
        savings("savings_25", 25.0, "25 € ahorrados", "Suficiente para una entrada de cine con palomitas."),
        savings("savings_50", 50.0, "50 € ahorrados", "Suficiente para una cena fuera."),
        savings("savings_100", 100.0, "100 € ahorrados", "Unas zapatillas nuevas, o lo que tú quieras."),
        savings("savings_250", 250.0, "250 € ahorrados", "Una escapada de fin de semana."),
        savings("savings_500", 500.0, "500 € ahorrados", "Un capricho grande y bien merecido."),
        streak("streak_3", 3.0, "3 días seguidos", "El primer paso ya está dado."),
        streak("streak_7", 7.0, "Una semana", "Siete días cumpliendo tu objetivo."),
        streak("streak_14", 14.0, "Dos semanas", "El hábito empieza a cambiar."),
        streak("streak_30", 30.0, "Un mes", "Un mes entero en tu rumbo."),
        streak("streak_60", 60.0, "Dos meses", "Esto ya es parte de ti."),
        streak("streak_100", 100.0, "100 días", "Tres cifras. Enhorabuena."),
    )

    private fun health(key: String, hours: Double, title: String, description: String) =
        MilestoneEntity(key = key, type = MilestoneType.HEALTH, title = title, description = description, threshold = hours, unlockedAt = null)

    private fun savings(key: String, euros: Double, title: String, description: String) =
        MilestoneEntity(key = key, type = MilestoneType.SAVINGS, title = title, description = description, threshold = euros, unlockedAt = null)

    private fun streak(key: String, days: Double, title: String, description: String) =
        MilestoneEntity(key = key, type = MilestoneType.STREAK, title = title, description = description, threshold = days, unlockedAt = null)
}
