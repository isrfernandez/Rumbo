package app.rumbo.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rumbo.R
import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.model.UserGoal
import app.rumbo.ui.components.formatEuros
import app.rumbo.ui.components.formatUbe
import app.rumbo.ui.theme.AuroraOrbs
import app.rumbo.ui.theme.ElectricGradient
import app.rumbo.ui.theme.Frost
import app.rumbo.ui.theme.Glow
import app.rumbo.ui.theme.flowingGradient
import app.rumbo.ui.theme.halo
import app.rumbo.ui.theme.rememberBreath
import java.time.format.DateTimeFormatter
import java.util.Locale

private val StartDateFormat = DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es-ES"))

@Composable
fun SettingsScreen(
    onEditGoal: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val goal by viewModel.goal.collectAsStateWithLifecycle()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { GoalHero(goal, onEditGoal) }
        item {
            Text(
                "Muy pronto",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp),
            )
        }
        item { SoonRow(R.drawable.ic_drink_beer, "Tus bebidas", "Edita el catálogo, tamaños, graduación y precios.") }
        item { SoonRow(R.drawable.ic_flame, "Avisos amables", "Recordatorios antes de tus horas difíciles y un resumen por la noche.") }
    }
}

@Composable
private fun GoalHero(goal: UserGoal?, onEditGoal: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .flowingGradient(),
    ) {
        AuroraOrbs(Modifier.matchParentSize())
        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Ajustes", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tu rumbo", style = MaterialTheme.typography.labelMedium, color = Frost)
                    if (goal == null) {
                        Text("Aún no has fijado tu objetivo", style = MaterialTheme.typography.titleLarge)
                    } else {
                        GoalSummary(goal)
                    }
                }
            }
            EditGoalButton(if (goal == null) "Fijar mi objetivo" else "Cambiar mi objetivo", onEditGoal)
        }
    }
}

@Composable
private fun GoalSummary(goal: UserGoal) {
    if (goal.mode == GoalMode.ABSTAIN) {
        Text("Cero alcohol", style = MaterialTheme.typography.headlineLarge)
        Text("Dejarlo del todo", style = MaterialTheme.typography.titleMedium, color = Frost)
    } else {
        Text("${goal.dailyLimitUbe.formatUbe()} UBE al día", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Como mucho ${goal.weeklyLimitUbe.formatUbe()} UBE a la semana · etapa ${goal.currentStage}",
            style = MaterialTheme.typography.titleMedium,
            color = Frost,
        )
    }
    HorizontalDivider(color = Color.White.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 6.dp))
    Text(
        "Partías de ${(goal.baselineWeeklyUbe / 7).formatUbe()} UBE y ${(goal.baselineWeeklySpend / 7).formatEuros()} al día.",
        style = MaterialTheme.typography.bodyMedium,
    )
    Text(
        "En camino desde el ${goal.startDate.format(StartDateFormat)}.",
        style = MaterialTheme.typography.bodyMedium,
        color = Frost,
    )
}

@Composable
private fun EditGoalButton(label: String, onClick: () -> Unit) {
    val breath = rememberBreath(periodMillis = 2400, label = "editGoal")
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .halo(Glow.copy(alpha = 0.7f), radius = 14.dp, cornerRadius = 28.dp, intensity = { 0.4f + 0.4f * breath() }),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(ElectricGradient),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(painterResource(R.drawable.ic_tune), contentDescription = null, modifier = Modifier.size(20.dp))
                Text(label, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SoonRow(icon: Int, title: String, body: String) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
