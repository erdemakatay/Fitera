package com.fitera.app.ui.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitera.app.ui.auth.AuthInputRules
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effect = Channel<LoginEffect>(Channel.BUFFERED)
    val effect: Flow<LoginEffect> = _effect.receiveAsFlow()

    fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> reduce { it.copy(email = intent.value) }
            is LoginIntent.PasswordChanged -> reduce { it.copy(password = intent.value) }
            is LoginIntent.PasswordVisibilityToggled -> reduce { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            is LoginIntent.ForgotPasswordClicked -> sendEffect(LoginEffect.NavigateToForgotPassword)
            // TODO(Auth): Google ile giriş (Credential Manager + Supabase) ve hesabı olmayan kullanıcının
            //  rıza akışı backend batch'inde eklenir.
            is LoginIntent.GoogleClicked -> Unit
            // TODO(Auth): gerçek giriş backend batch'inde; şimdilik geçerli form doğrudan ana sayfayı açar.
            is LoginIntent.SubmitClicked -> onSubmitClicked()
            is LoginIntent.RegisterClicked -> sendEffect(LoginEffect.NavigateToRegister)
            is LoginIntent.BackClicked -> sendEffect(LoginEffect.NavigateBack)
        }
    }

    /** Her değişiklikten sonra "Giriş yap"ın aktifliği yeniden hesaplanır. */
    private fun reduce(transform: (LoginUiState) -> LoginUiState) {
        _uiState.update { state ->
            val next = transform(state)
            next.copy(isSubmitEnabled = next.isValid())
        }
    }

    private fun onSubmitClicked() {
        if (_uiState.value.isSubmitEnabled) sendEffect(LoginEffect.NavigateToMain)
    }

    private fun sendEffect(effect: LoginEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

// Kayıttakiyle aynı kurallar: girişte de şifre en az 8 karakter (kullanıcı kararı, 17.12.2026).
private fun LoginUiState.isValid(): Boolean =
    AuthInputRules.isValidEmail(email) && AuthInputRules.isValidPassword(password)
