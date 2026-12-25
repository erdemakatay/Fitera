package com.fitera.app.ui.home.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitera.app.data.model.CalendarDay
import com.fitera.app.data.model.TodaySummary
import com.fitera.app.data.onboarding.OnboardingRepository
import com.fitera.app.data.profile.ProfileRepository
import com.fitera.app.data.today.TodayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import kotlin.math.roundToInt

private const val MorningStartHour = 5
private const val AfternoonStartHour = 12
private const val EveningStartHour = 18
private const val NightStartHour = 22

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val todayRepository: TodayRepository,
    private val profileRepository: ProfileRepository,
    private val onboardingRepository: OnboardingRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect: Flow<HomeEffect> = _effect.receiveAsFlow()

    private var today: CalendarDay? = null
    private var summaryJob: Job? = null

    init {
        viewModelScope.launch {
            profileRepository.name.collect { name -> _uiState.update { it.copy(name = name) } }
        }
        viewModelScope.launch {
            onboardingRepository.answers.collect { answers ->
                _uiState.update {
                    it.copy(
                        weeklySchedule = answers.weeklySchedule,
                        trainingGoal = answers.trainingGoal,
                        limitedAreas = answers.limitedAreas.orEmpty(),
                    )
                }
            }
        }
        onTimeChanged(System.currentTimeMillis())
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.TimeChanged -> onTimeChanged(intent.nowMillis)
            is HomeIntent.WaterAdded -> changeWater(intent.ml)
            is HomeIntent.WaterRemoved -> changeWater(-intent.ml)
            is HomeIntent.ProfileClicked -> sendEffect(HomeEffect.NavigateToProfile)
            is HomeIntent.StartWorkoutClicked -> sendEffect(HomeEffect.NavigateToWorkout)
            is HomeIntent.CreateProgramClicked -> sendEffect(HomeEffect.NavigateToProgramCreation)
        }
    }

    private fun onTimeChanged(nowMillis: Long) {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        _uiState.update { it.copy(nowMillis = nowMillis, dayPart = dayPartAt(now[Calendar.HOUR_OF_DAY])) }

        val day = CalendarDay(now[Calendar.YEAR], now[Calendar.MONTH] + 1, now[Calendar.DAY_OF_MONTH])
        if (day == today) return
        today = day
        summaryJob?.cancel()
        summaryJob = viewModelScope.launch {
            todayRepository.summary(day).collect { summary ->
                _uiState.update { it.copy(today = summary, goalsPercent = summary.goalsPercent()) }
            }
        }
    }

    private fun changeWater(deltaMl: Int) {
        val day = today ?: return
        viewModelScope.launch { todayRepository.changeWater(day, deltaMl) }
    }

    private fun sendEffect(effect: HomeEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

private fun dayPartAt(hour: Int): DayPart = when (hour) {
    in MorningStartHour until AfternoonStartHour -> DayPart.MORNING
    in AfternoonStartHour until EveningStartHour -> DayPart.AFTERNOON
    in EveningStartHour until NightStartHour -> DayPart.EVENING
    else -> DayPart.NIGHT
}

private fun TodaySummary.goalsPercent(): Int? {
    val goals = listOf(waterMl, steps ?: return null, calories ?: return null, sleepMinutes ?: return null)
    return (goals.map { it.fraction }.average() * 100).roundToInt()
}
