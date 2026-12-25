package com.fitera.app.data.today

import com.fitera.app.data.model.CalendarDay
import com.fitera.app.data.model.TodaySummary
import kotlinx.coroutines.flow.Flow

interface TodayRepository {

    fun summary(day: CalendarDay): Flow<TodaySummary>

    suspend fun changeWater(day: CalendarDay, deltaMl: Int)
}
