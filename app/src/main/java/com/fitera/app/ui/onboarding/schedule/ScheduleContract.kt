package com.fitera.app.ui.onboarding.schedule

val DaysPerWeekOptions = (1..7).toList()
val MinutesPerSessionOptions = (30..120 step 15).toList()

data class ScheduleUiState(
    val daysPerWeek: Int = 4,
    val minutesPerSession: Int = 45,
    val weeklyMinutes: Int = 0,
)

sealed interface ScheduleIntent {
    data class DaysChanged(val daysPerWeek: Int) : ScheduleIntent

    data class MinutesChanged(val minutesPerSession: Int) : ScheduleIntent

    data object ContinueClicked : ScheduleIntent

    data object BackClicked : ScheduleIntent
}

sealed interface ScheduleEffect {
    data object NavigateToLimitations : ScheduleEffect

    data object NavigateBack : ScheduleEffect
}
