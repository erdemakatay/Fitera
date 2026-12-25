package com.fitera.app.data.model

const val DailyWaterGoalMl = 2_500

data class CalendarDay(val year: Int, val month: Int, val dayOfMonth: Int)

data class GoalProgress(val value: Int, val goal: Int) {
    val fraction: Float get() = (value / goal.toFloat()).coerceIn(0f, 1f)
}

data class TodayWorkout(
    val name: String,
    val focus: String,
    val minutes: Int,
    val moveCount: Int,
)

data class TodaySummary(
    val waterMl: GoalProgress = GoalProgress(value = 0, goal = DailyWaterGoalMl),
    val workout: TodayWorkout? = null,
    val streakDays: Int? = null,
    val coachNote: String? = null,
    val steps: GoalProgress? = null,
    val calories: GoalProgress? = null,
    val sleepMinutes: GoalProgress? = null,
)
