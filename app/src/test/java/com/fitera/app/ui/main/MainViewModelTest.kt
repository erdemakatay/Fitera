package com.fitera.app.ui.main

import com.fitera.app.data.model.AppTheme
import com.fitera.app.data.settings.FakeSettingsRepository
import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `tema okununca yüklendi olarak işaretlenir`() = runTest {
        val repository = FakeSettingsRepository(storedTheme = null)
        val viewModel = MainViewModel(repository)
        advanceUntilIdle()
        assertEquals(false, viewModel.uiState.value.isThemeLoaded)

        repository.storedTheme.value = AppTheme.KUM
        advanceUntilIdle()

        assertEquals(MainUiState(appTheme = AppTheme.KUM, isThemeLoaded = true), viewModel.uiState.value)
    }

    @Test
    fun `tema başka ekranda değişince uygulamanın teması da değişir`() = runTest {
        val repository = FakeSettingsRepository(storedTheme = AppTheme.ONYX)
        val viewModel = MainViewModel(repository)
        advanceUntilIdle()

        repository.setAppTheme(AppTheme.GRAFIT)
        advanceUntilIdle()

        assertEquals(AppTheme.GRAFIT, viewModel.uiState.value.appTheme)
    }
}
