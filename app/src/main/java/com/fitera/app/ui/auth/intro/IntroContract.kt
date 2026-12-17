package com.fitera.app.ui.auth.intro


data class IntroUiState(
    val pageCount: Int = 3,
    val currentPage: Int = 0,
)

sealed interface IntroIntent {
    data object SkipClicked : IntroIntent

    data object PrimaryClicked : IntroIntent

    data class PageChanged(val page: Int) : IntroIntent
}

sealed interface IntroEffect {
    data object NavigateToRegister : IntroEffect
}
