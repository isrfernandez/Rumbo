package app.rumbo.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rumbo.R
import app.rumbo.domain.calc.AlcoholMath
import app.rumbo.domain.model.Dashboard
import app.rumbo.domain.model.DayStatus
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.usecase.FeedbackMessages
import app.rumbo.ui.components.GradientProgressRing
import app.rumbo.ui.components.formatEuros
import app.rumbo.ui.components.formatThousands
import app.rumbo.ui.components.formatUbe
import app.rumbo.ui.theme.AuroraOrbs
import app.rumbo.ui.theme.ElectricGradient
import app.rumbo.ui.theme.Frost
import app.rumbo.ui.theme.Glow
import app.rumbo.ui.theme.Iris
import app.rumbo.ui.theme.LocalRumboDark
import app.rumbo.ui.theme.NearLimit
import app.rumbo.ui.theme.WarningGlow
import app.rumbo.ui.theme.flowingGradient
import app.rumbo.ui.theme.halo
import app.rumbo.ui.theme.rememberBreath
import app.rumbo.ui.theme.icon
import app.rumbo.ui.theme.palette
import app.rumbo.ui.theme.shortLabel
import java.time.LocalTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val snackbar = remember { SnackbarHostState() }
    val bubbles = remember { mutableStateListOf<Bubble>() }
    var showAll by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.logged.collect { result ->
            haptics.performHapticFeedback(
                if (result.status == DayStatus.OVER_LIMIT) HapticFeedbackType.Reject else HapticFeedbackType.Confirm,
            )
            bubbles += Bubble(result.consumptionId, "+${result.addedUbe.formatUbe()} UBE")
            launch {
                val action = snackbar.showSnackbar(
                    message = FeedbackMessages.afterLog(result),
                    actionLabel = "Deshacer",
                    duration = SnackbarDuration.Short,
                )
                if (action == SnackbarResult.ActionPerformed) viewModel.undo(result.consumptionId)
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        val dashboard = state.dashboard
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Hero(dashboard, bubbles, onBubbleDone = { bubbles.remove(it) })
            if (dashboard != null) {
                StatsRow(dashboard, Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp))
            }
            Row(
                Modifier.padding(start = 24.dp, end = 12.dp, top = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("¿Qué has tomado?", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = { showAll = true }) { Text("Más bebidas") }
            }
            Row(
                Modifier.padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.quickAdd.take(4).forEach { drink ->
                    DrinkTile(drink, onClick = { viewModel.log(drink) }, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(56.dp))
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 32.dp))
    }

    if (showAll) {
        AllDrinksSheet(
            drinks = state.allDrinks,
            onPick = { viewModel.log(it); showAll = false },
            onDismiss = { showAll = false },
        )
    }
}

/** Burbuja "+0,8 UBE" que sube y se desvanece junto al anillo. */
data class Bubble(val id: Long, val text: String)

@Composable
private fun Hero(
    dashboard: Dashboard?,
    bubbles: List<Bubble>,
    onBubbleDone: (Bubble) -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .flowingGradient(),
    ) {
        // Orbes de luz que orbitan despacio sobre el degradado.
        AuroraOrbs(Modifier.matchParentSize())

        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 28.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(greeting(), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text(statusLine(dashboard), style = MaterialTheme.typography.bodyMedium, color = Frost)
                }
                StreakPill(dashboard?.currentStreak ?: 0)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                RingWithNumbers(dashboard)
                bubbles.forEach { bubble ->
                    FloatingBubble(bubble, onDone = { onBubbleDone(bubble) })
                }
            }
        }
    }
}

@Composable
private fun RingWithNumbers(dashboard: Dashboard?) {
    val status = dashboard?.status ?: DayStatus.CLEAR
    val end by animateColorAsState(
        when (status) {
            DayStatus.CLEAR, DayStatus.ON_TRACK -> Glow
            DayStatus.NEAR_LIMIT -> NearLimit
            DayStatus.OVER_LIMIT -> WarningGlow
        },
        label = "ringColor",
    )
    // El halo del anillo respira con el color del estado del día.
    val breath = rememberBreath(periodMillis = 2800, label = "ringHalo")
    val ube by animateFloatAsState(
        (dashboard?.today?.ube ?: 0.0).toFloat(),
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "ube",
    )
    GradientProgressRing(
        progress = dashboard?.dayProgress ?: 0f,
        colors = listOf(Iris, end),
        trackColor = Color.White.copy(alpha = 0.14f),
        size = 210.dp,
        strokeWidth = 20.dp,
        modifier = Modifier.halo(end.copy(alpha = 0.55f), radius = 30.dp, intensity = { 0.55f + 0.45f * breath() }),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(ube.toDouble().formatUbe(), style = MaterialTheme.typography.displayLarge, color = Color.White)
            val limitText = when {
                dashboard == null -> ""
                dashboard.goal.mode == GoalMode.ABSTAIN -> "UBE hoy · meta 0"
                else -> "de ${dashboard.goal.dailyLimitUbe.formatUbe()} UBE hoy"
            }
            Text(limitText, style = MaterialTheme.typography.bodyMedium, color = Frost)
            AnimatedContent(
                targetState = status,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "chip",
            ) { s ->
                Text(
                    chipText(s),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun BoxScope.FloatingBubble(bubble: Bubble, onDone: () -> Unit) {
    val progress = remember(bubble.id) { Animatable(0f) }
    LaunchedEffect(bubble.id) {
        progress.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
        onDone()
    }
    val p = progress.value
    Text(
        bubble.text,
        style = MaterialTheme.typography.titleMedium,
        color = Glow,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = (-12).dp, y = (40 - 60 * p).dp)
            .graphicsLayer {
                alpha = if (p < 0.2f) p / 0.2f else 1f - (p - 0.2f) / 0.8f
                val s = 0.8f + 0.4f * minOf(1f, p * 3)
                scaleX = s
                scaleY = s
            },
    )
}

@Composable
private fun StreakPill(days: Int) {
    val flame = rememberInfiniteTransition(label = "flame")
    val scale by flame.animateFloat(1f, 1.15f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "flameScale")
    Row(
        Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(start = 10.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            painterResource(R.drawable.ic_flame_filled),
            contentDescription = "Racha",
            tint = if (days > 0) Glow else Color.White.copy(alpha = 0.5f),
            modifier = Modifier
                .size(22.dp)
                .then(if (days > 0) Modifier.halo(Glow.copy(alpha = 0.6f), radius = 8.dp) else Modifier)
                .scale(if (days > 0) scale else 1f),
        )
        Text(days.toString(), style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

@Composable
private fun StatsRow(dashboard: Dashboard, modifier: Modifier = Modifier) {
    val saved by animateFloatAsState(dashboard.savedEuros.toFloat(), tween(900), label = "saved")
    val kcal by animateFloatAsState(dashboard.avoidedKcal.toFloat(), tween(900), label = "kcal")
    val night = LocalRumboDark.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatChip(
            "Racha",
            if (dashboard.currentStreak == 1) "1 día" else "${dashboard.currentStreak} días",
            if (night) listOf(Color(0xFF241552), Color(0xFF16224A)) else listOf(Color(0xFFEDE7FF), Color(0xFFE3E9FF)),
            if (night) Color(0xFFE2D8FF) else Color(0xFF3B1A86),
            Modifier.weight(1f),
        )
        StatChip(
            "Ahorrado",
            saved.toDouble().roundForDisplay().formatEuros(),
            if (night) listOf(Color(0xFF0B2E3A), Color(0xFF0D2440)) else listOf(Color(0xFFD3F2FB), Color(0xFFE0F7FF)),
            if (night) Color(0xFFBFF3FF) else Color(0xFF003E52),
            Modifier.weight(1f),
        )
        StatChip(
            "kcal evitadas",
            kcal.toInt().formatThousands(),
            if (night) listOf(Color(0xFF15204F), Color(0xFF16224A)) else listOf(Color(0xFFDCE6FF), Color(0xFFE6ECF8)),
            if (night) Color(0xFFD5DEFF) else Color(0xFF1A2A8A),
            Modifier.weight(1f),
        )
    }
}

private fun Double.roundForDisplay(): Double = Math.round(this).toDouble()

@Composable
private fun StatChip(label: String, value: String, container: List<Color>, ink: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(container))
            .padding(12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = ink)
        Text(value, style = MaterialTheme.typography.headlineSmall, color = ink, maxLines = 1)
    }
}

@Composable
private fun DrinkTile(drink: DrinkType, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = drink.palette()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.9f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tileScale",
    )
    // Al pulsar, la tarjeta se enciende con un halo de su color.
    val glow by animateFloatAsState(if (pressed) 1f else 0f, tween(if (pressed) 120 else 600), label = "tileGlow")
    Card(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.container),
        modifier = modifier
            .height(108.dp)
            .scale(scale)
            .halo(palette.accent, radius = 14.dp, cornerRadius = 22.dp, intensity = { glow }),
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .halo(palette.accent.copy(alpha = 0.5f), radius = 6.dp)
                    .background(Brush.linearGradient(listOf(palette.accent, palette.accent.copy(alpha = 0.75f))), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(drink.icon()), contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Text(drink.shortLabel(), style = MaterialTheme.typography.titleSmall, color = palette.ink, modifier = Modifier.padding(top = 4.dp))
            Text("+${AlcoholMath.ube(drink).formatUbe()} UBE", style = MaterialTheme.typography.labelSmall, color = palette.ink)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AllDrinksSheet(drinks: List<DrinkType>, onPick: (DrinkType) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { GlowHandle() },
    ) {
        Text("Todas las bebidas", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp))
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(drinks, key = { _, drink -> drink.id }) { index, drink ->
                val palette = drink.palette()
                // Entrada en cascada: cada fila sube y aparece un instante después de la anterior.
                val appear = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    delay(35L * index.coerceAtMost(10))
                    appear.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow))
                }
                Card(
                    onClick = { onPick(drink) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = palette.container),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = appear.value.coerceIn(0f, 1f)
                            translationY = (1f - appear.value) * 28.dp.toPx()
                        },
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .halo(palette.accent.copy(alpha = 0.45f), radius = 6.dp)
                                .background(palette.accent, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(painterResource(drink.icon()), contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(drink.name, style = MaterialTheme.typography.labelLarge, color = palette.ink)
                            Text("${drink.volumeMl} ml · ${drink.abvPercent.formatUbe()} %", style = MaterialTheme.typography.bodySmall, color = palette.ink)
                        }
                        Text("+${AlcoholMath.ube(drink).formatUbe()} UBE", style = MaterialTheme.typography.labelMedium, color = palette.ink, textAlign = TextAlign.End)
                    }
                }
            }
        }
    }
}

/** Asa del panel: una píldora en degradado eléctrico con halo que respira. */
@Composable
private fun GlowHandle() {
    val breath = rememberBreath(periodMillis = 2000, label = "handle")
    Box(
        Modifier
            .padding(vertical = 14.dp)
            .size(width = 44.dp, height = 5.dp)
            .halo(Glow.copy(alpha = 0.7f), radius = 8.dp, cornerRadius = 3.dp, intensity = { 0.4f + 0.6f * breath() })
            .background(ElectricGradient, RoundedCornerShape(3.dp)),
    )
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 6..13 -> "¡Buenos días!"
    in 14..20 -> "¡Buenas tardes!"
    else -> "¡Buenas noches!"
}

private fun statusLine(dashboard: Dashboard?): String = when {
    dashboard == null -> ""
    dashboard.goal.mode == GoalMode.ABSTAIN && dashboard.status == DayStatus.CLEAR ->
        "${dashboard.hoursSober.toInt()} horas sin alcohol"
    dashboard.status == DayStatus.CLEAR -> "Hoy, de momento, cero"
    dashboard.status == DayStatus.OVER_LIMIT -> "Mañana es otro día"
    else -> "Te quedan ${dashboard.remainingUbe.formatUbe()} UBE hoy"
}

private fun chipText(status: DayStatus): String = when (status) {
    DayStatus.CLEAR -> "Día limpio"
    DayStatus.ON_TRACK -> "Vas genial"
    DayStatus.NEAR_LIMIT -> "Cerca del límite"
    DayStatus.OVER_LIMIT -> "Límite superado"
}
