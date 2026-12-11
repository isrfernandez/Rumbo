package app.rumbo.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rumbo.domain.calc.Baseline
import app.rumbo.domain.calc.BaselineCalculator
import app.rumbo.domain.calc.baseline
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.model.UserGoal
import app.rumbo.domain.repository.DrinkTypeRepository
import app.rumbo.domain.repository.GoalRepository
import app.rumbo.domain.usecase.SaveGoalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Cómo prefiere contar el usuario su consumo habitual. */
enum class ServingsPeriod(val label: String, val per: String, val max: Int) {
    DAY("Por día", "al día", 30),
    WEEK("Por semana", "a la semana", 99),
}

/** Pasos del asistente. La bienvenida solo sale la primera vez; el gasto, si hay bebidas marcadas. */
enum class OnboardingStep { WELCOME, HABITS, SPEND, GOAL, SUMMARY }

data class OnboardingUiState(
    /** false hasta saber si ya hay un objetivo guardado (evita un parpadeo de la bienvenida). */
    val loaded: Boolean = false,
    /** Objetivo que se está editando desde Ajustes; null en el primer arranque. */
    val previous: UserGoal? = null,
    val step: OnboardingStep = OnboardingStep.WELCOME,
    /** Catálogo con los precios ya ajustados por el usuario. */
    val drinks: List<DrinkType> = emptyList(),
    val period: ServingsPeriod = ServingsPeriod.DAY,
    /** Raciones de cada bebida en un día o una semana normal, según [period]. */
    val servings: Map<Long, Int> = emptyMap(),
    /** Precio medio por consumición que indica el usuario, por bebida. */
    val prices: Map<Long, Double> = emptyMap(),
    val mode: GoalMode = GoalMode.REDUCE,
    val dailyLimit: Double? = null,
    val saving: Boolean = false,
    val done: Boolean = false,
) {
    val isEditing: Boolean get() = previous != null

    val hasServings: Boolean get() = servings.values.any { it > 0 }

    /** Bebidas marcadas en el consumo habitual, para el paso del gasto. */
    val selectedDrinks: List<DrinkType> get() = drinks.filter { (servings[it.id] ?: 0) > 0 }

    val steps: List<OnboardingStep>
        get() = buildList {
            if (!isEditing) add(OnboardingStep.WELCOME)
            add(OnboardingStep.HABITS)
            if (hasServings) add(OnboardingStep.SPEND)
            add(OnboardingStep.GOAL)
            add(OnboardingStep.SUMMARY)
        }

    val stepIndex: Int get() = steps.indexOf(step).coerceAtLeast(0)
    val isFirstStep: Boolean get() = stepIndex == 0
    val isLastStep: Boolean get() = stepIndex == steps.lastIndex

    /** Al editar sin tocar las bebidas se conserva la línea base guardada. */
    val keepsPreviousBaseline: Boolean get() = isEditing && !hasServings

    val baseline: Baseline
        get() = previous?.takeIf { !hasServings }?.baseline
            ?: drinks.associateWith { (servings[it.id] ?: 0).toDouble() }.filterValues { it > 0 }.let {
                if (period == ServingsPeriod.DAY) BaselineCalculator.computeFromDaily(it) else BaselineCalculator.compute(it)
            }

    val suggestedLimit: Double get() = BaselineCalculator.suggestedDailyLimit(baseline)
    val effectiveLimit: Double get() = if (mode == GoalMode.ABSTAIN) 0.0 else dailyLimit ?: suggestedLimit

    val isLowBaseline: Boolean get() = BaselineCalculator.isLowBaseline(baseline)

    val suggestsMedicalAdvice: Boolean get() = BaselineCalculator.suggestsMedicalAdvice(baseline)

    /** Límite semanal: nunca por encima de un 25 % menos que la línea base. */
    val effectiveWeeklyLimit: Double
        get() = if (mode == GoalMode.ABSTAIN) 0.0 else BaselineCalculator.weeklyLimit(baseline, effectiveLimit)

    /** Ahorro mensual estimado si se cumple el límite semanal. */
    val monthlySavingsEstimate: Double
        get() = BaselineCalculator.monthlySavings(baseline, effectiveWeeklyLimit)

    val dailyUbe: Double get() = baseline.weeklyUbe / 7
    val dailySpend: Double get() = baseline.weeklySpend / 7

    /** Gasto medio por consumición de lo que se bebe ahora. */
    val averagePricePerServing: Double
        get() {
            val count = selectedDrinks.sumOf { servings[it.id] ?: 0 }
            val spend = if (period == ServingsPeriod.DAY) dailySpend else baseline.weeklySpend
            return if (count == 0) 0.0 else spend / count
        }
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val drinkTypes: DrinkTypeRepository,
    private val goals: GoalRepository,
    private val saveGoal: SaveGoalUseCase,
) : ViewModel() {

    private val form = MutableStateFlow(OnboardingUiState())

    val state: StateFlow<OnboardingUiState> = combine(form, drinkTypes.observeActive()) { f, drinks ->
        f.copy(
            drinks = drinks
                .filter { it.abvPercent > 0 }
                .map { d -> f.prices[d.id]?.let { d.copy(price = it) } ?: d },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OnboardingUiState())

    init {
        viewModelScope.launch {
            val previous = goals.getActive()
            form.update {
                if (previous == null) {
                    it.copy(loaded = true)
                } else {
                    it.copy(
                        loaded = true,
                        previous = previous,
                        step = OnboardingStep.HABITS,
                        mode = previous.mode,
                        dailyLimit = previous.dailyLimitUbe.takeIf { l -> previous.mode == GoalMode.REDUCE && l > 0 },
                    )
                }
            }
        }
    }

    fun changeServings(drink: DrinkType, delta: Int) = form.update {
        val current = it.servings[drink.id] ?: 0
        it.copy(servings = it.servings + (drink.id to (current + delta).coerceIn(0, it.period.max)))
    }

    /** Cambia entre contar por día o por semana, convirtiendo lo ya marcado. */
    fun selectPeriod(period: ServingsPeriod) = form.update { s ->
        if (s.period == period) return@update s
        val converted = s.servings.mapValues { (_, n) ->
            if (period == ServingsPeriod.WEEK) n * 7 else Math.round(n / 7.0).toInt()
        }.mapValues { (_, n) -> n.coerceIn(0, period.max) }
        s.copy(period = period, servings = converted)
    }

    /** Precio redondeado a 10 céntimos. */
    fun changePrice(drink: DrinkType, price: Double) = form.update {
        val rounded = (price * 10).roundToInt() / 10.0
        it.copy(prices = it.prices + (drink.id to rounded.coerceIn(0.0, 99.0)))
    }

    fun selectMode(mode: GoalMode) = form.update { it.copy(mode = mode) }

    fun changeLimit(limit: Double) = form.update { it.copy(dailyLimit = limit) }

    fun next() = form.update { s -> s.copy(step = s.steps.getOrElse(s.steps.indexOf(s.step) + 1) { s.step }) }

    fun back() = form.update { s -> s.copy(step = s.steps.getOrElse(s.steps.indexOf(s.step) - 1) { s.step }) }

    fun finish() {
        val s = state.value
        if (s.saving) return
        form.update { it.copy(saving = true) }
        viewModelScope.launch {
            // El gasto por consumición queda en el catálogo: así el ahorro y los informes usan tus precios.
            s.drinks.filter { it.id in s.prices }.forEach { drinkTypes.upsert(it) }
            saveGoal(s.mode, s.effectiveLimit, s.baseline, s.previous)
            // En el primer arranque la raíz pasa sola a Hoy; al editar, la pantalla se cierra.
            form.update { it.copy(done = true) }
        }
    }
}
