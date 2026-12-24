package com.fitera.app.ui.onboarding.theme

import com.fitera.app.data.model.AppTheme
import com.fitera.app.data.settings.FakeSettingsRepository
import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ThemeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `kayıtlı tema okununca seçili gelir`() = runTest {
        val viewModel = ThemeViewModel(FakeSettingsRepository(storedTheme = AppTheme.ADACAYI))
        assertNull(viewModel.uiState.value.selectedTheme)

        advanceUntilIdle()

        assertEquals(AppTheme.ADACAYI, viewModel.uiState.value.selectedTheme)
    }

    @Test
    fun `temaya dokununca hemen saklanır ve seçim kayıttan gelir`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = ThemeViewModel(repository)

        viewModel.onIntent(ThemeIntent.ThemeSelected(AppTheme.KUM))
        advanceUntilIdle()

        assertEquals(AppTheme.KUM, repository.storedTheme.value)
        assertEquals(AppTheme.KUM, viewModel.uiState.value.selectedTheme)
    }

    @Test
    fun `tema saklanamazsa seçim değişmez`() = runTest {
        val repository = FakeSettingsRepository(storedTheme = AppTheme.GRAFIT)
        repository.writeResult = Result.failure(IOException())
        val viewModel = ThemeViewModel(repository)

        viewModel.onIntent(ThemeIntent.ThemeSelected(AppTheme.KUM))
        advanceUntilIdle()

        assertEquals(AppTheme.GRAFIT, viewModel.uiState.value.selectedTheme)
    }

    @Test
    fun `başla deyince ana ekrana geçilir`() = runTest {
        val viewModel = ThemeViewModel(FakeSettingsRepository())

        viewModel.onIntent(ThemeIntent.StartClicked)

        assertEquals(ThemeEffect.NavigateToMain, viewModel.effect.first())
    }

    @Test
    fun `geri basınca önceki adıma dönülür`() = runTest {
        val viewModel = ThemeViewModel(FakeSettingsRepository())

        viewModel.onIntent(ThemeIntent.BackClicked)

        assertEquals(ThemeEffect.NavigateBack, viewModel.effect.first())
    }
}
