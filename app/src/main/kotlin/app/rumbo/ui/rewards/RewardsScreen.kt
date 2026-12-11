package app.rumbo.ui.rewards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rumbo.domain.model.Milestone
import app.rumbo.ui.components.formatEuros
import app.rumbo.ui.theme.ElectricGradient
import app.rumbo.ui.theme.Glow
import app.rumbo.ui.theme.halo

@Composable
fun RewardsScreen(viewModel: RewardsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { Text("Tus logros", style = MaterialTheme.typography.headlineMedium) }
        item { SectionTitle("Tu cuerpo se recupera") }
        items(state.health, key = { it.key }) { MilestoneRow(it, badge = healthBadge(it.threshold)) }
        item { SectionTitle("Ahorro") }
        items(state.savings, key = { it.key }) { MilestoneRow(it, badge = it.threshold.formatEuros()) }
        item { SectionTitle("Rachas") }
        items(state.streaks, key = { it.key }) { MilestoneRow(it, badge = "${it.threshold.toInt()} d") }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
}

@Composable
private fun MilestoneRow(milestone: Milestone, badge: String) {
    val colors = MaterialTheme.colorScheme
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .then(
                        if (milestone.isUnlocked) {
                            // Logro conseguido: medalla en degradado eléctrico que brilla.
                            Modifier
                                .halo(Glow.copy(alpha = 0.55f), radius = 10.dp)
                                .background(ElectricGradient, CircleShape)
                        } else {
                            Modifier.background(colors.surfaceVariant, CircleShape)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (milestone.isUnlocked) Color.White else colors.onSurfaceVariant,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(milestone.title, style = MaterialTheme.typography.labelLarge)
                Text(milestone.description, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

private fun healthBadge(hours: Double): String =
    if (hours < 96) "${hours.toInt()} h" else "${(hours / 24).toInt()} d"
