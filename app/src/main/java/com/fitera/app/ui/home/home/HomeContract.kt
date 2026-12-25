package com.fitera.app.ui.home.home

import com.fitera.app.data.model.BodyArea
import com.fitera.app.data.model.TodaySummary
import com.fitera.app.data.model.TrainingGoal
import com.fitera.app.data.model.WeeklySchedule

enum class DayPart { MORNING, AFTERNOON, EVENING, NIGHT }

data class HomeUiState(
    val nowMillis: Long = 0L,
    val dayPart: DayPart = DayPart.MORNING,
    val name: String? = null,
    val weeklySchedule: WeeklySchedule? = null,
    val trainingGoal: TrainingGoal? = null,
    val limitedAreas: Set<BodyArea> = emptySet(),
    val today: TodaySummary = TodaySummary(),
    val goalsPercent: Int? = null,
)

sealed interface HomeIntent {
    data class TimeChanged(val nowMillis: Long) : HomeIntent

    data class WaterAdded(val ml: Int) : HomeIntent

    data class WaterRemoved(val ml: Int) : HomeIntent

    data object ProfileClicked : HomeIntent

    data object StartWorkoutClicked : HomeIntent

    data object CreateProgramClicked : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToProfile : HomeEffect

    data object NavigateToWorkout : HomeEffect

    data object NavigateToProgramCreation : HomeEffect
}
