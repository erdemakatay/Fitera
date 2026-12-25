package com.fitera.app.data.today

import com.fitera.app.data.model.CalendarDay
import com.fitera.app.data.model.GoalProgress
import com.fitera.app.data.model.TodaySummary
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InMemoryTodayRepositoryTest {

    private val repository = InMemoryTodayRepository()
    private val today = CalendarDay(year = 2026, month = 12, dayOfMonth = 25)
    private val tomorrow = today.copy(dayOfMonth = 26)

    @Test
    fun `kaynağı olmayan alanlar boştur, su sıfırdan başlar`() = runTest {
        assertEquals(TodaySummary(waterMl = GoalProgress(value = 0, goal = 2_500)), repository.summary(today).first())
    }

    @Test
    fun `eklenen ve çıkarılan su toplanır`() = runTest {
        repository.changeWater(today, 200)
        repository.changeWater(today, 300)
        repository.changeWater(today, -200)

        assertEquals(300, waterOn(today))
    }

    @Test
    fun `su sıfırın altına inmez, on litreyi aşmaz`() = runTest {
        repository.changeWater(today, 100)
        repository.changeWater(today, -200)
        assertEquals(0, waterOn(today))

        repository.changeWater(today, 9_900)
        repository.changeWater(today, 200)
        assertEquals(10_000, waterOn(today))
    }

    @Test
    fun `bir günün suyu öbür güne geçmez`() = runTest {
        repository.changeWater(today, 400)

        assertEquals(0, waterOn(tomorrow))
        assertEquals(400, waterOn(today))
    }

    private suspend fun waterOn(day: CalendarDay): Int = repository.summary(day).first().waterMl.value
}
