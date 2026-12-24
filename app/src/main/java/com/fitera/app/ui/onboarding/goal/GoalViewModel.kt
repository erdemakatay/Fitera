package com.fitera.app.ui.onboarding.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitera.app.data.model.TrainingGoal
import com.fitera.app.data.onboarding.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalUiState())
    val uiState: StateFlow<GoalUiState> = _uiState.asStateFlow()

    private val _effect = Channel<GoalEffect>(Channel.BUFFERED)
    val effect: Flow<GoalEffect> = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            val saved = onboardingRepository.answers.first().trainingGoal ?: return@launch
            reduce { it.copy(goal = saved.goal, level = saved.level, places = saved.places) }
        }
    }

    fun onIntent(intent: GoalIntent) {
        when (intent) {
            is GoalIntent.GoalSelected -> reduce { it.copy(goal = intent.goal) }
            is GoalIntent.LevelSelected -> reduce { it.copy(level = intent.level) }
            is GoalIntent.PlaceToggled -> reduce { state ->
                val isSelected = intent.place in state.places
                state.copy(places = if (isSelected) state.places - intent.place else state.places + intent.place)
            }
            is GoalIntent.ContinueClicked -> if (_uiState.value.isContinueEnabled) saveThen(GoalEffect.NavigateToSchedule)
            is GoalIntent.BackClicked -> saveThen(GoalEffect.NavigateBack)
        }
    }

    private fun saveThen(effect: GoalEffect) {
        val answer = _uiState.value.toAnswer()
        viewModelScope.launch {
            if (answer != null) onboardingRepository.saveTrainingGoal(answer)
            _effect.send(effect)
        }
    }

    private fun reduce(transform: (GoalUiState) -> GoalUiState) {
        _uiState.update { state ->
            val next = transform(state)
            next.copy(isContinueEnabled = next.toAnswer() != null)
        }
    }
}

private fun GoalUiState.toAnswer(): TrainingGoal? {
    if (goal == null || level == null || places.isEmpty()) return null
    return TrainingGoal(goal = goal, level = level, places = places)
}
