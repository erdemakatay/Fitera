package com.fitera.app.ui.main

import com.fitera.app.data.model.AppTheme

data class MainUiState(
    val appTheme: AppTheme = AppTheme.Default,
    val isThemeLoaded: Boolean = false,
)
