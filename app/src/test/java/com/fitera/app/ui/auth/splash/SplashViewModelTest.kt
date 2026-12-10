package com.fitera.app.ui.auth.splash

import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SplashViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `başlangıç durumu ilk sayfayı gösterir`() {
        val viewModel = SplashViewModel()

        assertEquals(SplashUiState(pageCount = 2, currentPage = 0), viewModel.uiState.value)
    }

    @Test
    fun `ekrana dokununca tanıtıma geçiş effect'i gönderilir`() = runTest {
        val viewModel = SplashViewModel()

        viewModel.onIntent(SplashIntent.ScreenTapped)

        assertEquals(SplashEffect.NavigateToIntro, viewModel.effect.first())
    }

    @Test
    fun `dokunma durumu değiştirmez`() = runTest {
        val viewModel = SplashViewModel()
        val before = viewModel.uiState.value

        viewModel.onIntent(SplashIntent.ScreenTapped)
        viewModel.effect.first()

        assertEquals(before, viewModel.uiState.value)
    }
}
