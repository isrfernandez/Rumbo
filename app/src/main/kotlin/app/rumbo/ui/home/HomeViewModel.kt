package app.rumbo.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rumbo.domain.model.ConsumptionSource
import app.rumbo.domain.model.Dashboard
import app.rumbo.domain.model.DrinkType
import app.rumbo.domain.repository.DrinkTypeRepository
import app.rumbo.domain.usecase.LogConsumptionUseCase
import app.rumbo.domain.usecase.LogResult
import app.rumbo.domain.usecase.ObserveDashboardUseCase
import app.rumbo.domain.usecase.UndoConsumptionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val dashboard: Dashboard? = null,
    val quickAdd: List<DrinkType> = emptyList(),
    val allDrinks: List<DrinkType> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeDashboard: ObserveDashboardUseCase,
    drinkTypes: DrinkTypeRepository,
    private val logConsumption: LogConsumptionUseCase,
    private val undoConsumption: UndoConsumptionUseCase,
) : ViewModel() {

    val state: StateFlow<HomeUiState> = combine(
        observeDashboard(),
        drinkTypes.observeQuickAdd(),
        drinkTypes.observeActive(),
    ) { dashboard, quick, all ->
        HomeUiState(dashboard, quick, all)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private val _logged = Channel<LogResult>(Channel.BUFFERED)

    /** Cada registro completado, para animar el "+UBE", vibrar y ofrecer deshacer. */
    val logged: Flow<LogResult> = _logged.receiveAsFlow()

    fun log(drink: DrinkType, source: ConsumptionSource = ConsumptionSource.QUICK_ADD) {
        viewModelScope.launch {
            logConsumption(drink.id, 1.0, source)?.let { _logged.send(it) }
        }
    }

    fun undo(consumptionId: Long) {
        viewModelScope.launch { undoConsumption(consumptionId) }
    }
}
