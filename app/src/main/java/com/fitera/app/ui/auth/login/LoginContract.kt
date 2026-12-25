package com.fitera.app.ui.auth.login

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isSubmitEnabled: Boolean = false,
)

sealed interface LoginIntent {
    data class EmailChanged(val value: String) : LoginIntent

    data class PasswordChanged(val value: String) : LoginIntent

    data object PasswordVisibilityToggled : LoginIntent

    data object ForgotPasswordClicked : LoginIntent

    data object GoogleClicked : LoginIntent

    data object SubmitClicked : LoginIntent

    data object RegisterClicked : LoginIntent

    data object BackClicked : LoginIntent
}

sealed interface LoginEffect {
    data object NavigateBack : LoginEffect

    data object NavigateToRegister : LoginEffect

    data object NavigateToForgotPassword : LoginEffect

    data object NavigateToMain : LoginEffect
}
