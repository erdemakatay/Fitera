package com.fitera.app.ui.onboarding.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitera.app.data.model.WeeklySchedule
import com.fitera.app.data.onboarding.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState().withWeeklyTotal())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ScheduleEffect>(Channel.BUFFERED)
    val effect: Flow<ScheduleEffect> = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            val saved = onboardingRepository.answers.first().weeklySchedule ?: return@launch
            reduce { it.copy(daysPerWeek = saved.daysPerWeek, minutesPerSession = saved.minutesPerSession) }
        }
    }

    fun onIntent(intent: ScheduleIntent) {
        when (intent) {
            is ScheduleIntent.DaysChanged -> reduce { it.copy(daysPerWeek = intent.daysPerWeek) }
            is ScheduleIntent.MinutesChanged -> reduce { it.copy(minutesPerSession = intent.minutesPerSession) }
            is ScheduleIntent.ContinueClicked -> saveThen(ScheduleEffect.NavigateToLimitations)
            is ScheduleIntent.BackClicked -> saveThen(ScheduleEffect.NavigateBack)
        }
    }

    private fun saveThen(effect: ScheduleEffect) {
        val state = _uiState.value
        viewModelScope.launch {
            onboardingRepository.saveWeeklySchedule(WeeklySchedule(state.daysPerWeek, state.minutesPerSession))
            _effect.send(effect)
        }
    }

    private fun reduce(transform: (ScheduleUiState) -> ScheduleUiState) {
        _uiState.update { transform(it).withWeeklyTotal() }
    }
}

private fun ScheduleUiState.withWeeklyTotal(): ScheduleUiState = copy(weeklyMinutes = daysPerWeek * minutesPerSession)
