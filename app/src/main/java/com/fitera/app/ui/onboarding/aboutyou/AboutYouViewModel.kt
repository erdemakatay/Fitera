package com.fitera.app.ui.onboarding.aboutyou

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitera.app.data.model.AboutYou
import com.fitera.app.data.model.Sex
import com.fitera.app.data.onboarding.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt

private const val OldestAge = 90
private const val YoungestAge = 16
private const val StartAge = 26

private const val FemaleStartHeightCm = 165
private const val MaleStartHeightCm = 175

private const val FemaleMiddleIndex = 22.0
private const val MaleMiddleIndex = 24.5
private const val ThinnestBodyMass = -0.2

@HiltViewModel
class AboutYouViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
) : ViewModel() {

    private val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    private val _uiState = MutableStateFlow(
        AboutYouUiState(
            birthYears = currentYear - OldestAge..currentYear - YoungestAge,
            birthYear = currentYear - StartAge,
        ).withDerivedFields(),
    )
    val uiState: StateFlow<AboutYouUiState> = _uiState.asStateFlow()

    private val _effect = Channel<AboutYouEffect>(Channel.BUFFERED)
    val effect: Flow<AboutYouEffect> = _effect.receiveAsFlow()

    init {
        viewModelScope.launch { onboardingRepository.clear() }
    }

    fun onIntent(intent: AboutYouIntent) {
        when (intent) {
            is AboutYouIntent.SexSelected -> reduce { it.withSex(intent.sex) }
            is AboutYouIntent.BirthYearChanged -> reduce { it.copy(birthYear = intent.year) }
            is AboutYouIntent.HeightChanged -> reduce { it.copy(heightCm = intent.heightCm) }
            is AboutYouIntent.WeightChanged -> reduce { it.copy(weightKg = intent.weightKg, isWeightChosen = true) }
            is AboutYouIntent.ContinueClicked -> onContinueClicked()
            is AboutYouIntent.BackClicked -> moveTo(_uiState.value.question.ordinal - 1)
        }
    }

    private fun onContinueClicked() {
        val state = _uiState.value
        if (!state.isContinueEnabled || state.sex == null) return
        if (state.question != AboutYouQuestion.entries.last()) {
            moveTo(state.question.ordinal + 1)
            return
        }
        val aboutYou = AboutYou(
            sex = state.sex,
            birthYear = state.birthYear,
            heightCm = state.heightCm,
            weightKg = state.weightKg,
        )
        viewModelScope.launch {
            onboardingRepository.saveAboutYou(aboutYou)
            _effect.send(AboutYouEffect.NavigateToGoal)
        }
    }

    private fun moveTo(questionIndex: Int) {
        val question = AboutYouQuestion.entries.getOrNull(questionIndex) ?: return
        reduce { it.copy(question = question) }
    }

    private fun reduce(transform: (AboutYouUiState) -> AboutYouUiState) {
        _uiState.update { transform(it).withDerivedFields() }
    }

    private fun AboutYouUiState.withDerivedFields(): AboutYouUiState {
        val weightKg = if (isWeightChosen || sex == null) weightKg else sex.startWeightKg(heightCm)
        return copy(
            age = currentYear - birthYear,
            weightKg = weightKg,
            bodyMass = if (isWeightChosen && sex != null) sex.bodyMass(heightCm, weightKg) else 0f,
            isContinueEnabled = sex != null,
        )
    }
}

private fun AboutYouUiState.withSex(newSex: Sex): AboutYouUiState = if (newSex == sex) {
    this
} else {
    copy(
        sex = newSex,
        heightCm = if (newSex == Sex.MALE) MaleStartHeightCm else FemaleStartHeightCm,
        isWeightChosen = false,
    )
}

private val Sex.middleIndex: Double
    get() = if (this == Sex.MALE) MaleMiddleIndex else FemaleMiddleIndex

private fun Sex.startWeightKg(heightCm: Int): Double =
    (middleIndex * squareMeters(heightCm) * WeightStepsPerKg).roundToInt() / WeightStepsPerKg.toDouble()

private fun Sex.bodyMass(heightCm: Int, weightKg: Double): Float {
    val ratio = weightKg / squareMeters(heightCm) / middleIndex - 1.0
    val mass = if (ratio < 0) max(ThinnestBodyMass, ratio / 2) else 1.0 - exp(-ratio)
    return mass.toFloat()
}

private fun squareMeters(heightCm: Int): Double = (heightCm / 100.0) * (heightCm / 100.0)
