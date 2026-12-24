package com.fitera.app.ui.onboarding.limitations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitera.app.data.model.BodyArea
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
class LimitationsViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LimitationsUiState())
    val uiState: StateFlow<LimitationsUiState> = _uiState.asStateFlow()

    private val _effect = Channel<LimitationsEffect>(Channel.BUFFERED)
    val effect: Flow<LimitationsEffect> = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            val answers = onboardingRepository.answers.first()
            reduce {
                it.copy(
                    sex = answers.aboutYou?.sex,
                    areas = answers.limitedAreas.orEmpty(),
                    isNoneSelected = answers.limitedAreas?.isEmpty() == true,
                )
            }
        }
    }

    fun onIntent(intent: LimitationsIntent) {
        when (intent) {
            is LimitationsIntent.AreaToggled -> reduce { it.withToggled(intent.area) }
            is LimitationsIntent.NoneToggled -> reduce {
                it.copy(areas = emptySet(), isNoneSelected = !it.isNoneSelected)
            }
            is LimitationsIntent.ContinueClicked -> if (_uiState.value.isContinueEnabled) {
                saveThen(LimitationsEffect.NavigateToTheme)
            }
            is LimitationsIntent.BackClicked -> saveThen(LimitationsEffect.NavigateBack)
        }
    }

    private fun saveThen(effect: LimitationsEffect) {
        val state = _uiState.value
        viewModelScope.launch {
            if (state.isContinueEnabled) onboardingRepository.saveLimitedAreas(state.areas)
            _effect.send(effect)
        }
    }

    private fun reduce(transform: (LimitationsUiState) -> LimitationsUiState) {
        _uiState.update { state ->
            val next = transform(state)
            next.copy(isContinueEnabled = next.isNoneSelected || next.areas.isNotEmpty())
        }
    }
}

private fun LimitationsUiState.withToggled(area: BodyArea): LimitationsUiState =
    copy(areas = if (area in areas) areas - area else areas + area, isNoneSelected = false)
