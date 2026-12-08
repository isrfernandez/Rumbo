package app.rumbo.ui.rewards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rumbo.domain.model.Milestone
import app.rumbo.domain.model.MilestoneType
import app.rumbo.domain.repository.MilestoneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RewardsUiState(
    val health: List<Milestone> = emptyList(),
    val savings: List<Milestone> = emptyList(),
    val streaks: List<Milestone> = emptyList(),
)

@HiltViewModel
class RewardsViewModel @Inject constructor(
    milestones: MilestoneRepository,
) : ViewModel() {
    val state: StateFlow<RewardsUiState> = milestones.observeAll()
        .map { all ->
            RewardsUiState(
                health = all.filter { it.type == MilestoneType.HEALTH },
                savings = all.filter { it.type == MilestoneType.SAVINGS },
                streaks = all.filter { it.type == MilestoneType.STREAK },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RewardsUiState())
}
