package com.fitera.app.ui.auth.splash


data class SplashUiState(
    val pageCount: Int = 2,
    val currentPage: Int = 0,
)

sealed interface SplashIntent {
    data object ScreenTapped : SplashIntent
}

sealed interface SplashEffect {
    data object NavigateToIntro : SplashEffect
}
