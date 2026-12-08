package app.rumbo.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rumbo.domain.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class RootGate { Loading, Onboarding, Ready }

/** Decide si mostrar el onboarding (aún no hay objetivo) o la app. */
@HiltViewModel
class RootViewModel @Inject constructor(goals: GoalRepository) : ViewModel() {
    val gate: StateFlow<RootGate> = goals.observeActive()
        .map { if (it == null) RootGate.Onboarding else RootGate.Ready }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RootGate.Loading)
}
