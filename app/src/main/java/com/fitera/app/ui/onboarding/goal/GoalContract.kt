package com.fitera.app.ui.onboarding.goal

import com.fitera.app.data.model.FitnessGoal
import com.fitera.app.data.model.FitnessLevel
import com.fitera.app.data.model.TrainingPlace

data class GoalUiState(
    val goal: FitnessGoal? = null,
    val level: FitnessLevel? = null,
    val places: Set<TrainingPlace> = emptySet(),
    val isContinueEnabled: Boolean = false,
)

sealed interface GoalIntent {
    data class GoalSelected(val goal: FitnessGoal) : GoalIntent

    data class LevelSelected(val level: FitnessLevel) : GoalIntent

    data class PlaceToggled(val place: TrainingPlace) : GoalIntent

    data object ContinueClicked : GoalIntent

    data object BackClicked : GoalIntent
}

sealed interface GoalEffect {
    data object NavigateToSchedule : GoalEffect

    data object NavigateBack : GoalEffect
}
