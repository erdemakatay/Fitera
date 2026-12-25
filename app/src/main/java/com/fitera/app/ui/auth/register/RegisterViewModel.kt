package com.fitera.app.ui.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitera.app.data.profile.ProfileRepository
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
class RegisterViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effect = Channel<RegisterEffect>(Channel.BUFFERED)
    val effect: Flow<RegisterEffect> = _effect.receiveAsFlow()

    fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.NameChanged -> reduce { it.copy(name = intent.value) }
            is RegisterIntent.EmailChanged -> reduce { it.copy(email = intent.value) }
            is RegisterIntent.PasswordChanged -> reduce { it.copy(password = intent.value) }
            is RegisterIntent.PasswordVisibilityToggled -> reduce { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            is RegisterIntent.ConsentCheckboxClicked -> onConsentCheckboxClicked(intent.document)
            is RegisterIntent.DocumentOpened -> openDocument(intent.document)
            is RegisterIntent.DocumentScrolledToEnd -> reduce {
                if (it.openDocument == null) it else it.copy(hasReachedDocumentEnd = true)
            }
            is RegisterIntent.DocumentAccepted -> onDocumentAccepted()
            is RegisterIntent.DocumentDismissed -> reduce { it.copy(openDocument = null, hasReachedDocumentEnd = false) }
            is RegisterIntent.GoogleClicked -> Unit
            // TODO(Auth): gerçek kayıt backend batch'inde; şimdilik geçerli form doğrudan ilk kurulumu açar.
            is RegisterIntent.SubmitClicked -> onSubmitClicked()
            is RegisterIntent.LoginClicked -> sendEffect(RegisterEffect.NavigateToLogin)
            is RegisterIntent.BackClicked -> sendEffect(RegisterEffect.NavigateBack)
        }
    }

    private fun onConsentCheckboxClicked(document: LegalDocument) {
        if (_uiState.value.isAccepted(document)) {
            reduce { it.withAccepted(document, accepted = false) }
        } else {
            openDocument(document)
        }
    }

    private fun openDocument(document: LegalDocument) {
        reduce { it.copy(openDocument = document, hasReachedDocumentEnd = false) }
    }

    private fun onDocumentAccepted() {
        reduce { state ->
            val document = state.openDocument
            if (document == null || !state.hasReachedDocumentEnd) {
                state
            } else {
                state.withAccepted(document, accepted = true)
                    .copy(openDocument = null, hasReachedDocumentEnd = false)
            }
        }
    }

    private fun onSubmitClicked() {
        val state = _uiState.value
        if (!state.isSubmitEnabled) return
        viewModelScope.launch {
            profileRepository.saveName(state.name.trim())
            _effect.send(RegisterEffect.NavigateToOnboarding)
        }
    }

    private fun reduce(transform: (RegisterUiState) -> RegisterUiState) {
        _uiState.update { state ->
            val next = transform(state)
            next.copy(isSubmitEnabled = next.isValid())
        }
    }

    private fun sendEffect(effect: RegisterEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

private fun RegisterUiState.isValid(): Boolean =
    name.isNotBlank() &&
        AuthInputRules.isValidEmail(email) &&
        AuthInputRules.isValidPassword(password) &&
        isTermsAccepted &&
        isHealthConsentAccepted

private fun RegisterUiState.isAccepted(document: LegalDocument): Boolean = when (document) {
    LegalDocument.TERMS_AND_PRIVACY -> isTermsAccepted
    LegalDocument.HEALTH_CONSENT -> isHealthConsentAccepted
}

private fun RegisterUiState.withAccepted(document: LegalDocument, accepted: Boolean): RegisterUiState =
    when (document) {
        LegalDocument.TERMS_AND_PRIVACY -> copy(isTermsAccepted = accepted)
        LegalDocument.HEALTH_CONSENT -> copy(isHealthConsentAccepted = accepted)
    }
