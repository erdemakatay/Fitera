package com.fitera.app.ui.auth.forgotpassword

data class ForgotPasswordUiState(
    val email: String = "",
    val isSubmitEnabled: Boolean = false,
)

sealed interface ForgotPasswordIntent {
    data class EmailChanged(val value: String) : ForgotPasswordIntent

    data object SubmitClicked : ForgotPasswordIntent

    data object LoginClicked : ForgotPasswordIntent

    data object BackClicked : ForgotPasswordIntent
}

sealed interface ForgotPasswordEffect {
    data object NavigateBack : ForgotPasswordEffect

    data object NavigateToLogin : ForgotPasswordEffect
}
