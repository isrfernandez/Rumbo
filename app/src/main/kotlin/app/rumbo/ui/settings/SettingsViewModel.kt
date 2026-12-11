package app.rumbo.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.rumbo.domain.model.UserGoal
import app.rumbo.domain.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class SettingsViewModel @Inject constructor(goals: GoalRepository) : ViewModel() {
    val goal: StateFlow<UserGoal?> = goals.observeActive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
