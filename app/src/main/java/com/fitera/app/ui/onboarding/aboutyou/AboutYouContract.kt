package com.fitera.app.ui.onboarding.aboutyou

import com.fitera.app.data.model.Sex

val HeightRangeCm = 120..230
val WeightRangeKg = 30..300

const val WeightStepsPerKg = 2

enum class AboutYouQuestion { SEX, BIRTH_YEAR, HEIGHT, WEIGHT }

data class AboutYouUiState(
    val question: AboutYouQuestion = AboutYouQuestion.SEX,
    val sex: Sex? = null,
    val birthYears: IntRange = 0..0,
    val birthYear: Int = 0,
    val age: Int = 0,
    val heightCm: Int = HeightRangeCm.first,
    val weightKg: Double = WeightRangeKg.first.toDouble(),
    val isWeightChosen: Boolean = false,
    val bodyMass: Float = 0f,
    val isContinueEnabled: Boolean = false,
)

sealed interface AboutYouIntent {
    data class SexSelected(val sex: Sex) : AboutYouIntent

    data class BirthYearChanged(val year: Int) : AboutYouIntent

    data class HeightChanged(val heightCm: Int) : AboutYouIntent

    data class WeightChanged(val weightKg: Double) : AboutYouIntent

    data object ContinueClicked : AboutYouIntent

    data object BackClicked : AboutYouIntent
}

sealed interface AboutYouEffect {
    data object NavigateToGoal : AboutYouEffect
}
