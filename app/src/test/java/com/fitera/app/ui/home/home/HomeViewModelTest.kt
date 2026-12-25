package com.fitera.app.ui.home.home

import com.fitera.app.data.model.BodyArea
import com.fitera.app.data.model.CalendarDay
import com.fitera.app.data.model.FitnessGoal
import com.fitera.app.data.model.FitnessLevel
import com.fitera.app.data.model.GoalProgress
import com.fitera.app.data.model.TodaySummary
import com.fitera.app.data.model.TrainingGoal
import com.fitera.app.data.model.TrainingPlace
import com.fitera.app.data.model.WeeklySchedule
import com.fitera.app.data.onboarding.InMemoryOnboardingRepository
import com.fitera.app.data.profile.InMemoryProfileRepository
import com.fitera.app.data.today.InMemoryTodayRepository
import com.fitera.app.data.today.TodayRepository
import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profileRepository = InMemoryProfileRepository()
    private val onboardingRepository = InMemoryOnboardingRepository()
    private val trainingGoal = TrainingGoal(FitnessGoal.GAIN_MUSCLE, FitnessLevel.INTERMEDIATE, setOf(TrainingPlace.GYM))
    private val fullDay = TodaySummary(
        waterMl = GoalProgress(value = 1_200, goal = 2_500),
        steps = GoalProgress(value = 6_240, goal = 10_000),
        calories = GoalProgress(value = 1_240, goal = 2_300),
        sleepMinutes = GoalProgress(value = 348, goal = 480),
    )

    @Test
    fun `ad ve kurulum cevapları ekrana gelir`() = runTest {
        profileRepository.saveName("Ece")
        onboardingRepository.saveTrainingGoal(trainingGoal)
        onboardingRepository.saveWeeklySchedule(WeeklySchedule(daysPerWeek = 4, minutesPerSession = 45))
        onboardingRepository.saveLimitedAreas(setOf(BodyArea.KNEE))
        val viewModel = homeViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Ece", state.name)
        assertEquals(trainingGoal, state.trainingGoal)
        assertEquals(WeeklySchedule(daysPerWeek = 4, minutesPerSession = 45), state.weeklySchedule)
        assertEquals(setOf(BodyArea.KNEE), state.limitedAreas)
    }

    @Test
    fun `selamlama saate göre değişir`() {
        val viewModel = homeViewModel()

        val times = listOf(4 to 59, 5 to 0, 11 to 59, 12 to 0, 17 to 59, 18 to 0, 21 to 59, 22 to 0, 0 to 0)
        val dayParts = times.map { (hour, minute) ->
            viewModel.onIntent(HomeIntent.TimeChanged(millis(day = 25, hour = hour, minute = minute)))
            viewModel.uiState.value.dayPart
        }

        assertEquals(
            listOf(
                DayPart.NIGHT, DayPart.MORNING, DayPart.MORNING,
                DayPart.AFTERNOON, DayPart.AFTERNOON, DayPart.EVENING,
                DayPart.EVENING, DayPart.NIGHT, DayPart.NIGHT,
            ),
            dayParts,
        )
    }

    @Test
    fun `saat ilerleyince tarih yenilenir`() {
        val viewModel = homeViewModel()

        viewModel.onIntent(HomeIntent.TimeChanged(millis(day = 26, hour = 9)))

        assertEquals(millis(day = 26, hour = 9), viewModel.uiState.value.nowMillis)
    }

    @Test
    fun `su eklenir ve çıkarılır`() = runTest {
        val viewModel = homeViewModel()

        viewModel.onIntent(HomeIntent.WaterAdded(ml = 500))
        viewModel.onIntent(HomeIntent.WaterRemoved(ml = 200))
        advanceUntilIdle()

        assertEquals(300, viewModel.uiState.value.today.waterMl.value)
    }

    @Test
    fun `gün değişince su sıfırdan başlar, eski günün suyu korunur`() = runTest {
        val viewModel = homeViewModel()
        viewModel.onIntent(HomeIntent.TimeChanged(millis(day = 25, hour = 23)))
        viewModel.onIntent(HomeIntent.WaterAdded(ml = 400))
        advanceUntilIdle()

        viewModel.onIntent(HomeIntent.TimeChanged(millis(day = 26, hour = 0)))
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.today.waterMl.value)

        viewModel.onIntent(HomeIntent.WaterAdded(ml = 200))
        advanceUntilIdle()
        assertEquals(200, viewModel.uiState.value.today.waterMl.value)

        viewModel.onIntent(HomeIntent.TimeChanged(millis(day = 25, hour = 23)))
        advanceUntilIdle()
        assertEquals(400, viewModel.uiState.value.today.waterMl.value)
    }

    @Test
    fun `hedef yüzdesi dört hedefin ortalamasıdır`() = runTest {
        val viewModel = homeViewModel(SingleDayRepository(fullDay))
        advanceUntilIdle()

        assertEquals(fullDay, viewModel.uiState.value.today)
        assertEquals(59, viewModel.uiState.value.goalsPercent)
    }

    @Test
    fun `aşılan hedef yüzde yüz sayılır`() = runTest {
        val viewModel = homeViewModel(
            SingleDayRepository(fullDay.copy(waterMl = GoalProgress(5_000, 2_500), steps = GoalProgress(20_000, 10_000))),
        )
        advanceUntilIdle()

        assertEquals(82, viewModel.uiState.value.goalsPercent)
    }

    @Test
    fun `bir hedefin verisi yoksa yüzde gösterilmez`() = runTest {
        val viewModel = homeViewModel(SingleDayRepository(fullDay.copy(calories = null)))
        advanceUntilIdle()

        assertEquals(fullDay.copy(calories = null), viewModel.uiState.value.today)
        assertNull(viewModel.uiState.value.goalsPercent)
    }

    @Test
    fun `dokunulan yer kendi hedefine götürür`() = runTest {
        val viewModel = homeViewModel()

        viewModel.onIntent(HomeIntent.ProfileClicked)
        viewModel.onIntent(HomeIntent.StartWorkoutClicked)
        viewModel.onIntent(HomeIntent.CreateProgramClicked)

        assertEquals(
            listOf(HomeEffect.NavigateToProfile, HomeEffect.NavigateToWorkout, HomeEffect.NavigateToProgramCreation),
            viewModel.effect.take(3).toList(),
        )
    }

    private fun homeViewModel(todayRepository: TodayRepository = InMemoryTodayRepository()) =
        HomeViewModel(todayRepository, profileRepository, onboardingRepository)

    private fun millis(day: Int, hour: Int, minute: Int = 0): Long = Calendar.getInstance().run {
        clear()
        set(2026, Calendar.DECEMBER, day, hour, minute)
        timeInMillis
    }
}

private class SingleDayRepository(private val summary: TodaySummary) : TodayRepository {

    override fun summary(day: CalendarDay): Flow<TodaySummary> = flowOf(summary)

    override suspend fun changeWater(day: CalendarDay, deltaMl: Int) = Unit
}
