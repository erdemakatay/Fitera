package com.fitera.app.ui.auth.intro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
class IntroViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(IntroUiState())
    val uiState: StateFlow<IntroUiState> = _uiState.asStateFlow()

    private val _effect = Channel<IntroEffect>(Channel.BUFFERED)
    val effect: Flow<IntroEffect> = _effect.receiveAsFlow()

    fun onIntent(intent: IntroIntent) {
        when (intent) {
            is IntroIntent.SkipClicked -> sendEffect(IntroEffect.NavigateToRegister)
            is IntroIntent.PrimaryClicked -> onPrimaryClicked()
            is IntroIntent.PageChanged -> _uiState.update {
                it.copy(currentPage = intent.page.coerceIn(0, it.pageCount - 1))
            }
        }
    }

    private fun onPrimaryClicked() {
        val state = _uiState.value
        if (state.currentPage < state.pageCount - 1) {
            _uiState.update { it.copy(currentPage = it.currentPage + 1) }
        } else {
            sendEffect(IntroEffect.NavigateToRegister)
        }
    }

    private fun sendEffect(effect: IntroEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
