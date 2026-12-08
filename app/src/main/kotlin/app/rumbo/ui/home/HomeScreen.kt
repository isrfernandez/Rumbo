package app.rumbo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rumbo.R
import app.rumbo.domain.model.DrinkCategory
import app.rumbo.domain.model.DrinkType
import app.rumbo.ui.components.ProgressRing
import app.rumbo.ui.components.StatCard
import app.rumbo.ui.components.formatEuros
import app.rumbo.ui.components.formatThousands
import app.rumbo.ui.components.formatUbe
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeContent(state = state, onOpenSettings = onOpenSettings, onQuickAdd = viewModel::onQuickAdd)
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onOpenSettings: () -> Unit,
    onQuickAdd: (DrinkType) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(todayLabel(), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                Text("Hoy", style = MaterialTheme.typography.headlineMedium)
            }
            FilledIconButton(
                onClick = onOpenSettings,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = colors.surface, contentColor = colors.onSurface),
                modifier = Modifier.size(48.dp),
            ) {
                Icon(painterResource(R.drawable.ic_tune), contentDescription = "Ajustes")
            }
        }

        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProgressRing(
                    progress = state.progress,
                    color = if (state.isOverLimit) colors.error else colors.primary,
                    trackColor = colors.surfaceVariant,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.todayUbe.formatUbe(), style = MaterialTheme.typography.displayLarge)
                        Text("de ${state.dailyLimitUbe.formatUbe()} UBE hoy", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        Text("${state.todayGrams.formatUbe()} g de alcohol", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
                Text(
                    text = if (state.isOverLimit) "Hoy has pasado tu límite. Mañana es otro día." else "Vas dentro de tu objetivo",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (state.isOverLimit) colors.error else colors.primary,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "Racha",
                value = if (state.streakDays == 1) "1 día" else "${state.streakDays} días",
                detail = "cumpliendo límite",
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "Ahorrado",
                value = state.savedEuros.formatEuros(),
                detail = "y ${state.avoidedKcal.formatThousands()} kcal evitadas",
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
        }

        Text("Registro rápido", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            state.quickAdd.take(4).forEach { drink ->
                QuickAddButton(drink = drink, onClick = { onQuickAdd(drink) }, modifier = Modifier.weight(1f))
            }
        }
        // Deja sitio para el botón de micrófono que sobresale de la barra inferior.
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun QuickAddButton(drink: DrinkType, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // Provisional: en el paso 2 este cálculo pasa al motor de cálculo del dominio.
    val ube = drink.volumeMl * drink.abvPercent * 0.8 / 100 / 10
    val label = when (drink.category) {
        DrinkCategory.WINE -> "Vino"
        else -> drink.servingName.replaceFirstChar { it.titlecase() }
    }
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.height(88.dp),
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text("${drink.volumeMl} ml", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("+${ube.formatUbe()} UBE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun todayLabel(): String {
    val text = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES")))
    return text.replaceFirstChar { it.titlecase() }
}
