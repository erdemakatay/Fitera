package com.fitera.app.data.today

import com.fitera.app.data.model.CalendarDay
import com.fitera.app.data.model.DailyWaterGoalMl
import com.fitera.app.data.model.GoalProgress
import com.fitera.app.data.model.TodaySummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject

private const val MaxDailyWaterMl = 10_000

class InMemoryTodayRepository @Inject constructor() : TodayRepository {

    private val waterMlByDay = MutableStateFlow(emptyMap<CalendarDay, Int>())

    override fun summary(day: CalendarDay): Flow<TodaySummary> = waterMlByDay.map { waterMl ->
        TodaySummary(waterMl = GoalProgress(value = waterMl[day] ?: 0, goal = DailyWaterGoalMl))
    }

    override suspend fun changeWater(day: CalendarDay, deltaMl: Int) {
        waterMlByDay.update { waterMl ->
            waterMl + (day to ((waterMl[day] ?: 0) + deltaMl).coerceIn(0, MaxDailyWaterMl))
        }
    }
}
