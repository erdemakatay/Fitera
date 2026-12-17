package com.fitera.app.ui.auth.forgotpassword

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
class ForgotPasswordViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ForgotPasswordEffect>(Channel.BUFFERED)
    val effect: Flow<ForgotPasswordEffect> = _effect.receiveAsFlow()

    fun onIntent(intent: ForgotPasswordIntent) {
        when (intent) {
            is ForgotPasswordIntent.EmailChanged -> _uiState.update {
                it.copy(email = intent.value, isSubmitEnabled = AuthInputRules.isValidEmail(intent.value))
            }
            // TODO(Auth): Sıfırlama bağlantısının Supabase ile gönderilmesi ve "bağlantı gönderildi" durumu
            //  backend batch'inde eklenir; gönderim yokken başarı durumu gösterilmez.
            is ForgotPasswordIntent.SubmitClicked -> Unit
            is ForgotPasswordIntent.LoginClicked -> sendEffect(ForgotPasswordEffect.NavigateToLogin)
            is ForgotPasswordIntent.BackClicked -> sendEffect(ForgotPasswordEffect.NavigateBack)
        }
    }

    private fun sendEffect(effect: ForgotPasswordEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
