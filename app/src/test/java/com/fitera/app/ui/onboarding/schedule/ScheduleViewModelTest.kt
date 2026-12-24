package com.fitera.app.ui.onboarding.schedule

import com.fitera.app.data.model.WeeklySchedule
import com.fitera.app.data.onboarding.InMemoryOnboardingRepository
import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = InMemoryOnboardingRepository()

    @Test
    fun `4 gün 45 dakikadan başlar`() {
        val state = ScheduleViewModel(repository).uiState.value

        assertEquals(ScheduleUiState(daysPerWeek = 4, minutesPerSession = 45, weeklyMinutes = 180), state)
    }

    @Test
    fun `gün ve süre değişince haftalık toplam güncellenir`() {
        val viewModel = ScheduleViewModel(repository)

        viewModel.onIntent(ScheduleIntent.DaysChanged(DaysPerWeekOptions.last()))
        viewModel.onIntent(ScheduleIntent.MinutesChanged(MinutesPerSessionOptions.last()))
        assertEquals(ScheduleUiState(daysPerWeek = 7, minutesPerSession = 120, weeklyMinutes = 840), viewModel.uiState.value)

        viewModel.onIntent(ScheduleIntent.DaysChanged(DaysPerWeekOptions.first()))
        viewModel.onIntent(ScheduleIntent.MinutesChanged(MinutesPerSessionOptions.first()))
        assertEquals(ScheduleUiState(daysPerWeek = 1, minutesPerSession = 30, weeklyMinutes = 30), viewModel.uiState.value)
    }

    @Test
    fun `devam edince cevap saklanır ve dikkat adımına geçilir`() = runTest {
        val viewModel = ScheduleViewModel(repository)
        viewModel.onIntent(ScheduleIntent.DaysChanged(3))
        viewModel.onIntent(ScheduleIntent.MinutesChanged(75))

        viewModel.onIntent(ScheduleIntent.ContinueClicked)

        assertEquals(ScheduleEffect.NavigateToLimitations, viewModel.effect.first())
        assertEquals(
            WeeklySchedule(daysPerWeek = 3, minutesPerSession = 75),
            repository.answers.first().weeklySchedule,
        )
    }

    @Test
    fun `önceki cevap ekrana geri gelir`() = runTest {
        repository.saveWeeklySchedule(WeeklySchedule(daysPerWeek = 6, minutesPerSession = 105))

        val viewModel = ScheduleViewModel(repository)
        advanceUntilIdle()

        assertEquals(ScheduleUiState(daysPerWeek = 6, minutesPerSession = 105, weeklyMinutes = 630), viewModel.uiState.value)
    }

    @Test
    fun `geri dönerken verilmiş cevap da saklanır`() = runTest {
        val viewModel = ScheduleViewModel(repository)
        viewModel.onIntent(ScheduleIntent.DaysChanged(2))

        viewModel.onIntent(ScheduleIntent.BackClicked)
        advanceUntilIdle()

        assertEquals(
            WeeklySchedule(daysPerWeek = 2, minutesPerSession = 45),
            repository.answers.first().weeklySchedule,
        )
    }

    @Test
    fun `geri önceki adıma döner`() = runTest {
        val viewModel = ScheduleViewModel(repository)

        viewModel.onIntent(ScheduleIntent.BackClicked)

        assertEquals(ScheduleEffect.NavigateBack, viewModel.effect.first())
    }
}
