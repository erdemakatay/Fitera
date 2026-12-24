package com.fitera.app.ui.onboarding.limitations

import com.fitera.app.data.model.BodyArea
import com.fitera.app.data.model.Sex

data class LimitationsUiState(
    val sex: Sex? = null,
    val areas: Set<BodyArea> = emptySet(),
    val isNoneSelected: Boolean = false,
    val isContinueEnabled: Boolean = false,
)

sealed interface LimitationsIntent {
    data class AreaToggled(val area: BodyArea) : LimitationsIntent

    data object NoneToggled : LimitationsIntent

    data object ContinueClicked : LimitationsIntent

    data object BackClicked : LimitationsIntent
}

sealed interface LimitationsEffect {
    data object NavigateToTheme : LimitationsEffect

    data object NavigateBack : LimitationsEffect
}
