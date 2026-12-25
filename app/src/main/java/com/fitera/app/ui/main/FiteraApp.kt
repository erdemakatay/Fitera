package com.fitera.app.ui.main

import android.view.ViewTreeObserver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.ui.components.SharedPartsLayout
import com.fitera.app.ui.navigation.AppNavHost

@Composable
fun FiteraApp(viewModel: MainViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState.isThemeLoaded) {
        ThemeReveal(uiState.appTheme) {
            SharedPartsLayout { AppNavHost() }
        }
    } else {
        HoldFirstFrame()
    }
}

@Composable
private fun HoldFirstFrame() {
    val view = LocalView.current
    DisposableEffect(view) {
        val hold = ViewTreeObserver.OnPreDrawListener { false }
        view.viewTreeObserver.addOnPreDrawListener(hold)
        onDispose { view.viewTreeObserver.removeOnPreDrawListener(hold) }
    }
}
