package app.rumbo.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rumbo.domain.calc.Baseline
import app.rumbo.domain.calc.BaselineCalculator
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.model.GoalMode
import app.rumbo.domain.repository.DrinkTypeRepository
import app.rumbo.domain.usecase.SaveGoalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val step: Int = 0,
    val drinks: List<DrinkType> = emptyList(),
    val weeklyServings: Map<Long, Int> = emptyMap(),
    val mode: GoalMode = GoalMode.REDUCE,
    val dailyLimit: Double? = null,
    val saving: Boolean = false,
) {
    val baseline: Baseline
        get() = BaselineCalculator.compute(
            drinks.associateWith { (weeklyServings[it.id] ?: 0).toDouble() }.filterValues { it > 0 },
        )

    val suggestedLimit: Double get() = BaselineCalculator.suggestedDailyLimit(baseline)
    val effectiveLimit: Double get() = if (mode == GoalMode.ABSTAIN) 0.0 else dailyLimit ?: suggestedLimit

    val isLowBaseline: Boolean get() = BaselineCalculator.isLowBaseline(baseline)

    /** Límite semanal: nunca por encima de un 25 % menos que la línea base. */
    val effectiveWeeklyLimit: Double
        get() = if (mode == GoalMode.ABSTAIN) 0.0 else BaselineCalculator.weeklyLimit(baseline, effectiveLimit)

    /** Ahorro mensual estimado si se cumple el límite semanal. */
    val monthlySavingsEstimate: Double
        get() = BaselineCalculator.monthlySavings(baseline, effectiveWeeklyLimit)

    companion object {
        const val STEPS = 3
    }
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    drinkTypes: DrinkTypeRepository,
    private val saveGoal: SaveGoalUseCase,
) : ViewModel() {

    private val form = MutableStateFlow(OnboardingUiState())

    val state: StateFlow<OnboardingUiState> = combine(form, drinkTypes.observeActive()) { f, drinks ->
        f.copy(drinks = drinks.filter { it.abvPercent > 0 })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OnboardingUiState())

    fun changeServings(drink: DrinkType, delta: Int) = form.update {
        val current = it.weeklyServings[drink.id] ?: 0
        it.copy(weeklyServings = it.weeklyServings + (drink.id to (current + delta).coerceIn(0, 99)))
    }

    fun selectMode(mode: GoalMode) = form.update { it.copy(mode = mode) }

    fun changeLimit(limit: Double) = form.update { it.copy(dailyLimit = limit) }

    fun next() = form.update { it.copy(step = (it.step + 1).coerceAtMost(OnboardingUiState.STEPS - 1)) }

    fun back() = form.update { it.copy(step = (it.step - 1).coerceAtLeast(0)) }

    fun finish() {
        val s = state.value
        if (s.saving) return
        form.update { it.copy(saving = true) }
        viewModelScope.launch {
            saveGoal(s.mode, s.effectiveLimit, s.baseline)
            // La raíz de la app observa el objetivo y pasa a la pantalla Hoy sola.
        }
    }
}
