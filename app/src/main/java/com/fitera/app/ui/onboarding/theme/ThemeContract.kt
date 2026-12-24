package com.fitera.app.ui.onboarding.theme

import com.fitera.app.data.model.AppTheme

data class ThemeUiState(
    val selectedTheme: AppTheme? = null,
)

sealed interface ThemeIntent {
    data class ThemeSelected(val theme: AppTheme) : ThemeIntent

    data object StartClicked : ThemeIntent

    data object BackClicked : ThemeIntent
}

sealed interface ThemeEffect {
    data object NavigateToMain : ThemeEffect

    data object NavigateBack : ThemeEffect
}
