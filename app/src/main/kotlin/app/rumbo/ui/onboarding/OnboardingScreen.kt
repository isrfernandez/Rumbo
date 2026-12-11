package app.rumbo.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rumbo.R
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.model.GoalMode
import app.rumbo.ui.components.formatEuros
import app.rumbo.ui.components.formatUbe
import app.rumbo.ui.theme.AuroraOrbs
import app.rumbo.ui.theme.ElectricGradient
import app.rumbo.ui.theme.Frost
import app.rumbo.ui.theme.Glow
import app.rumbo.ui.theme.flowingGradient
import app.rumbo.ui.theme.halo
import app.rumbo.ui.theme.rememberBreath
import app.rumbo.ui.theme.icon
import app.rumbo.ui.theme.palette

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit = {},
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(enabled = !state.isFirstStep || state.isEditing) {
        if (state.isFirstStep) onFinished() else viewModel.back()
    }
    LaunchedEffect(state.done) { if (state.done) onFinished() }

    if (!state.loaded) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Header(state, onClose = onFinished)
        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                val forward = targetState.ordinal > initialState.ordinal
                (slideInHorizontally { if (forward) it else -it } + fadeIn()) togetherWith
                    (slideOutHorizontally { if (forward) -it else it } + fadeOut())
            },
            label = "onboarding",
            modifier = Modifier.weight(1f),
        ) { step ->
            when (step) {
                OnboardingStep.WELCOME -> WelcomeStep()
                OnboardingStep.HABITS -> HabitsStep(state, viewModel::selectPeriod, viewModel::changeServings)
                OnboardingStep.SPEND -> SpendStep(state, viewModel::changePrice)
                OnboardingStep.GOAL -> GoalStep(state, viewModel::selectMode, viewModel::changeLimit)
                OnboardingStep.SUMMARY -> SummaryStep(state)
            }
        }
        Footer(
            state = state,
            onBack = viewModel::back,
            onNext = if (state.isLastStep) viewModel::finish else viewModel::next,
        )
    }
}

private fun OnboardingUiState.title(): Pair<String, String> = when (step) {
    OnboardingStep.WELCOME -> "Hola, soy Rumbo" to "Vamos a marcar juntos tu punto de partida y tu meta. Son tres minutos."
    OnboardingStep.HABITS ->
        if (isEditing) {
            "¿Ha cambiado lo que bebías?" to "Si tu punto de partida sigue igual, pasa directamente a la meta."
        } else {
            "¿Cuánto bebes normalmente?" to "Sin juicios: cuéntalo por día o por semana, como te resulte más fácil. Es tu punto de partida."
        }
    OnboardingStep.SPEND -> "¿Cuánto te cuesta cada una?" to "Pon lo que pagas de media. Así tu ahorro será real."
    OnboardingStep.GOAL -> "¿Cuál es tu rumbo?" to "Puedes cambiarlo cuando quieras desde Ajustes."
    OnboardingStep.SUMMARY ->
        if (isEditing) {
            "Tu nuevo rumbo" to "Tu racha y tu ahorro siguen contando desde el primer día."
        } else {
            "¡Todo listo!" to "Esto es lo que te espera."
        }
}

@Composable
private fun Header(state: OnboardingUiState, onClose: () -> Unit) {
    val (title, subtitle) = state.title()
    val total = state.steps.size
    val progress by animateFloatAsState((state.stepIndex + 1f) / total, label = "progress")
    Box(
        Modifier
            .fillMaxWidth()
            .flowingGradient(),
    ) {
        AuroraOrbs(Modifier.matchParentSize())
        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = Glow,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .halo(Glow.copy(alpha = 0.5f), radius = 6.dp, cornerRadius = 3.dp),
                )
                if (state.isEditing) {
                    IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = "Cerrar sin cambios", tint = Color.White)
                    }
                }
            }
            Text("Paso ${state.stepIndex + 1} de $total", style = MaterialTheme.typography.labelMedium, color = Frost)
            Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Frost)
        }
    }
}

@Composable
private fun WelcomeStep() {
    val breath = rememberBreath(periodMillis = 3200, label = "welcome")
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(96.dp)
                        .halo(Glow.copy(alpha = 0.7f), radius = 28.dp, intensity = { 0.55f + 0.45f * breath() })
                        .background(ElectricGradient, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_leaf), contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                }
            }
        }
        item { PromiseCard(R.drawable.ic_chart, "Datos reales, no impresiones", "Convertimos cada bebida en gramos de alcohol y UBE para que veas tu avance de verdad.") }
        item { PromiseCard(R.drawable.ic_leaf, "Sin juicios", "Si un día te pasas, se apunta y seguimos. Un tropiezo es un dato, no el final.") }
        item { PromiseCard(R.drawable.ic_trophy, "Cada paso cuenta", "Rachas, euros ahorrados y logros de salud que se desbloquean mientras avanzas.") }
    }
}

@Composable
private fun PromiseCard(icon: Int, title: String, body: String) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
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
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun HabitsStep(
    state: OnboardingUiState,
    onPeriod: (ServingsPeriod) -> Unit,
    onChange: (DrinkType, Int) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { PeriodSelector(state.period, onPeriod) }
        items(state.drinks, key = { it.id }) { drink ->
            ServingRow(drink, state.servings[drink.id] ?: 0, state.period, onChange)
        }
        item {
            val base = state.baseline
            Text(
                if (state.keepsPreviousBaseline) {
                    "Ahora partes de ${state.dailyUbe.formatUbe()} UBE y ${state.dailySpend.formatEuros()} al día. Toca + solo si ha cambiado."
                } else {
                    "Unas ${state.dailyUbe.formatUbe()} UBE y ${state.dailySpend.formatEuros()} al día (${base.weeklyUbe.formatUbe()} UBE y ${base.weeklySpend.formatEuros()} a la semana)."
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun PeriodSelector(selected: ServingsPeriod, onSelect: (ServingsPeriod) -> Unit) {
    val haptics = LocalHapticFeedback.current
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        ServingsPeriod.entries.forEachIndexed { index, period ->
            SegmentedButton(
                selected = period == selected,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSelect(period)
                },
                shape = SegmentedButtonDefaults.itemShape(index, ServingsPeriod.entries.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primary,
                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.height(48.dp),
            ) {
                Text(period.label, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ServingRow(drink: DrinkType, count: Int, period: ServingsPeriod, onChange: (DrinkType, Int) -> Unit) {
    val haptics = LocalHapticFeedback.current
    val palette = drink.palette()
    val container by animateColorAsState(if (count > 0) palette.container else MaterialTheme.colorScheme.surface, label = "row")
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = container),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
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
                Text("${drink.volumeMl} ml · ${drink.price.formatEuros()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StepperButton(R.drawable.ic_minus, "Quitar ${drink.name}", enabled = count > 0) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onChange(drink, -1)
            }
            Text(
                count.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
                modifier = Modifier.width(28.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            StepperButton(R.drawable.ic_plus, "Añadir ${drink.name} ${period.per}", enabled = count < period.max) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onChange(drink, +1)
            }
        }
    }
}

@Composable
private fun StepperButton(icon: Int, description: String, enabled: Boolean, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier.size(44.dp),
    ) {
        Icon(painterResource(icon), contentDescription = description)
    }
}

@Composable
private fun SpendStep(state: OnboardingUiState, onPrice: (DrinkType, Double) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(state.selectedDrinks, key = { it.id }) { drink ->
            PriceRow(drink, state.servings[drink.id] ?: 0, state.period, onPrice)
        }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${state.dailySpend.formatEuros()} al día", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${state.baseline.weeklySpend.formatEuros()} a la semana y unos ${(state.baseline.weeklySpend * 30 / 7).formatEuros()} al mes. ${state.averagePricePerServing.formatEuros()} de media por consumición.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceRow(drink: DrinkType, servings: Int, period: ServingsPeriod, onPrice: (DrinkType, Double) -> Unit) {
    val palette = drink.palette()
    val max = maxOf(15.0, drink.price * 2).toFloat()
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = palette.container),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    Text("$servings ${period.per}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(drink.price.formatEuros(), style = MaterialTheme.typography.titleLarge, color = palette.ink)
            }
            Slider(
                value = drink.price.toFloat().coerceAtMost(max),
                onValueChange = { onPrice(drink, it.toDouble()) },
                valueRange = 0f..max,
                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
                modifier = Modifier.semantics { contentDescription = "Precio de ${drink.name}" },
            )
        }
    }
}

@Composable
private fun MedicalNote() {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Antes de cortar, cuida tu cuerpo", style = MaterialTheme.typography.titleMedium)
            Text(
                "Con tu consumo de partida, bajar de golpe puede dar temblores, sudores, ansiedad o insomnio. Coméntalo con tu médico: te ayudará a hacerlo con seguridad.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun GoalStep(state: OnboardingUiState, onMode: (GoalMode) -> Unit, onLimit: (Double) -> Unit) {
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ModeCard(
            title = "Reducir poco a poco",
            body = "Un límite diario realista que iremos bajando por etapas.",
            selected = state.mode == GoalMode.REDUCE,
            onClick = { onMode(GoalMode.REDUCE) },
        )
        ModeCard(
            title = "Dejarlo del todo",
            body = "Cero alcohol. Celebraremos cada día y cada hito de salud.",
            selected = state.mode == GoalMode.ABSTAIN,
            onClick = { onMode(GoalMode.ABSTAIN) },
        )
        if (state.mode == GoalMode.REDUCE) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Límite diario", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${state.effectiveLimit.formatUbe()} UBE", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "Y como mucho ${state.effectiveWeeklyLimit.formatUbe()} UBE a la semana.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        if (state.isLowBaseline) {
                            "Ya bebes poco: te proponemos un máximo de ${state.suggestedLimit.formatUbe()} al día y un 25 % menos a la semana. Una caña son 0,8 UBE y una copa de vino, 1,6."
                        } else {
                            "Te sugerimos ${state.suggestedLimit.formatUbe()} al día, un 25 % menos que ahora. Una caña son 0,8 UBE y una copa de vino, 1,6."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Slider(
                        value = state.effectiveLimit.toFloat(),
                        onValueChange = { onLimit((Math.round(it * 2) / 2.0)) },
                        valueRange = 0.5f..8f,
                        steps = 14,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.secondary, activeTrackColor = MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
        if (state.suggestsMedicalAdvice) MedicalNote()
    }
}

@Composable
private fun ModeCard(title: String, body: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val glow by animateFloatAsState(if (selected) 1f else 0f, tween(450), label = "modeGlow")
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        border = if (selected) BorderStroke(2.dp, ElectricGradient) else null,
        colors = CardDefaults.cardColors(containerColor = if (selected) colors.primaryContainer else colors.surface),
        modifier = Modifier
            .fillMaxWidth()
            .halo(colors.primary.copy(alpha = 0.6f), radius = 14.dp, cornerRadius = 24.dp, intensity = { glow }),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            if (selected) {
                Box(Modifier.size(32.dp).background(colors.primary, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_check), contentDescription = "Seleccionado", tint = colors.onPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun SummaryStep(state: OnboardingUiState) {
    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SummaryCard(
            value = if (state.mode == GoalMode.ABSTAIN) "0 UBE" else "${state.effectiveLimit.formatUbe()} UBE",
            label = if (state.mode == GoalMode.ABSTAIN) "Tu meta: cero alcohol" else "al día, y ${state.effectiveWeeklyLimit.formatUbe()} UBE a la semana",
            container = MaterialTheme.colorScheme.primaryContainer,
            ink = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        SummaryCard(
            value = "~${state.monthlySavingsEstimate.formatEuros()}",
            label = "que puedes ahorrar al mes",
            container = MaterialTheme.colorScheme.secondaryContainer,
            ink = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Text(
            "Cada día que cumplas sumará a tu racha y desbloquearás logros de salud y de ahorro. Vamos a por ello.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SummaryCard(value: String, label: String, container: Color, ink: Color) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = container, contentColor = ink),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(22.dp)) {
            Text(value, style = MaterialTheme.typography.displayLarge)
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Footer(state: OnboardingUiState, onBack: () -> Unit, onNext: () -> Unit) {
    val last = state.isLastStep
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!state.isFirstStep) {
            TextButton(onClick = onBack, modifier = Modifier.height(56.dp)) { Text("Atrás", style = MaterialTheme.typography.labelLarge) }
        }
        Spacer(Modifier.weight(1f))
        val breath = rememberBreath(periodMillis = 2000, label = "cta")
        Button(
            onClick = onNext,
            enabled = !state.saving,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .height(56.dp)
                .halo(Glow.copy(alpha = 0.7f), radius = 14.dp, cornerRadius = 28.dp, intensity = { if (last) 0.5f + 0.5f * breath() else 0.45f }),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .background(ElectricGradient)
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    when {
                        last && state.isEditing -> "Guardar"
                        last -> "¡Empezar!"
                        state.step == OnboardingStep.WELCOME -> "Empezar"
                        else -> "Siguiente"
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
