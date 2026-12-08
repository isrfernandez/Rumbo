package app.rumbo.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.repository.DrinkTypeRepository
import app.rumbo.domain.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val todayUbe: Double = 0.0,
    val todayGrams: Double = 0.0,
    val dailyLimitUbe: Double = DEFAULT_DAILY_LIMIT,
    val streakDays: Int = 0,
    val savedEuros: Double = 0.0,
    val avoidedKcal: Int = 0,
    val quickAdd: List<DrinkType> = emptyList(),
) {
    val progress: Float get() = if (dailyLimitUbe > 0) (todayUbe / dailyLimitUbe).toFloat() else 0f
    val isOverLimit: Boolean get() = dailyLimitUbe > 0 && todayUbe > dailyLimitUbe

    companion object {
        /** Límite provisional hasta que exista el onboarding (paso 2). */
        const val DEFAULT_DAILY_LIMIT = 4.0
    }
}

/**
 * Paso 1: solo lee el catálogo de registro rápido y el objetivo.
 * El cálculo de UBE, racha y ahorro llega con el motor de cálculo (paso 2).
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    drinkTypes: DrinkTypeRepository,
    goals: GoalRepository,
) : ViewModel() {

    val state: StateFlow<HomeUiState> = combine(
        drinkTypes.observeQuickAdd(),
        goals.observeActive(),
    ) { quickAdd, goal ->
        HomeUiState(
            dailyLimitUbe = goal?.dailyLimitUbe ?: HomeUiState.DEFAULT_DAILY_LIMIT,
            quickAdd = quickAdd,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onQuickAdd(drink: DrinkType) {
        // Paso 2: registrar el consumo y recalcular.
    }
}
