package com.fitera.app.ui.onboarding.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitera.app.data.model.AppTheme
import com.fitera.app.data.settings.SettingsRepository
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
class ThemeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ThemeUiState())
    val uiState: StateFlow<ThemeUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ThemeEffect>(Channel.BUFFERED)
    val effect: Flow<ThemeEffect> = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            settingsRepository.appTheme.collect { theme -> _uiState.update { it.copy(selectedTheme = theme) } }
        }
    }

    fun onIntent(intent: ThemeIntent) {
        when (intent) {
            is ThemeIntent.ThemeSelected -> onThemeSelected(intent.theme)
            is ThemeIntent.StartClicked -> sendEffect(ThemeEffect.NavigateToMain)
            is ThemeIntent.BackClicked -> sendEffect(ThemeEffect.NavigateBack)
        }
    }

    private fun onThemeSelected(theme: AppTheme) {
        // TODO(ErrorMessages): hata metinleri belirlenince yazma hatası gösterilir.
        viewModelScope.launch { settingsRepository.setAppTheme(theme) }
    }

    private fun sendEffect(effect: ThemeEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
