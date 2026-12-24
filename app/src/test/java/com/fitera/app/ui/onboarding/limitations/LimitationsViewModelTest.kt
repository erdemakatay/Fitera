package com.fitera.app.ui.onboarding.limitations

import com.fitera.app.data.model.AboutYou
import com.fitera.app.data.model.BodyArea
import com.fitera.app.data.model.Sex
import com.fitera.app.data.onboarding.InMemoryOnboardingRepository
import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LimitationsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = InMemoryOnboardingRepository()

    @Test
    fun `bölge ya da hiçbiri seçilmeden devam edilmez`() = runTest {
        val viewModel = LimitationsViewModel(repository)

        viewModel.onIntent(LimitationsIntent.ContinueClicked)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isContinueEnabled)
        assertNull(repository.answers.first().limitedAreas)

        viewModel.onIntent(LimitationsIntent.AreaToggled(BodyArea.KNEE))
        assertTrue(viewModel.uiState.value.isContinueEnabled)
    }

    @Test
    fun `birden çok bölge seçilir, ikinci dokunuş kaldırır`() {
        val viewModel = LimitationsViewModel(repository)

        viewModel.onIntent(LimitationsIntent.AreaToggled(BodyArea.KNEE))
        viewModel.onIntent(LimitationsIntent.AreaToggled(BodyArea.SHOULDER))
        assertEquals(setOf(BodyArea.KNEE, BodyArea.SHOULDER), viewModel.uiState.value.areas)

        viewModel.onIntent(LimitationsIntent.AreaToggled(BodyArea.KNEE))
        assertEquals(setOf(BodyArea.SHOULDER), viewModel.uiState.value.areas)
    }

    @Test
    fun `hiçbiri bölgeleri siler, bölge hiçbirini kaldırır`() {
        val viewModel = LimitationsViewModel(repository)
        viewModel.onIntent(LimitationsIntent.AreaToggled(BodyArea.KNEE))

        viewModel.onIntent(LimitationsIntent.NoneToggled)
        assertEquals(
            LimitationsUiState(isNoneSelected = true, isContinueEnabled = true),
            viewModel.uiState.value,
        )

        viewModel.onIntent(LimitationsIntent.AreaToggled(BodyArea.HIP))
        assertEquals(
            LimitationsUiState(areas = setOf(BodyArea.HIP), isContinueEnabled = true),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `hiçbirine ikinci dokunuş seçimi kaldırır`() {
        val viewModel = LimitationsViewModel(repository)

        viewModel.onIntent(LimitationsIntent.NoneToggled)
        assertTrue(viewModel.uiState.value.isNoneSelected)
        viewModel.onIntent(LimitationsIntent.NoneToggled)

        assertEquals(LimitationsUiState(), viewModel.uiState.value)
    }

    @Test
    fun `seçilen bölgeler saklanır ve temaya geçilir`() = runTest {
        val viewModel = LimitationsViewModel(repository)
        viewModel.onIntent(LimitationsIntent.AreaToggled(BodyArea.LOWER_BACK))
        viewModel.onIntent(LimitationsIntent.AreaToggled(BodyArea.WRIST))

        viewModel.onIntent(LimitationsIntent.ContinueClicked)

        assertEquals(LimitationsEffect.NavigateToTheme, viewModel.effect.first())
        assertEquals(setOf(BodyArea.LOWER_BACK, BodyArea.WRIST), repository.answers.first().limitedAreas)
    }

    @Test
    fun `hiçbiri boş küme olarak saklanır`() = runTest {
        val viewModel = LimitationsViewModel(repository)
        viewModel.onIntent(LimitationsIntent.NoneToggled)

        viewModel.onIntent(LimitationsIntent.ContinueClicked)

        assertEquals(LimitationsEffect.NavigateToTheme, viewModel.effect.first())
        assertEquals(emptySet<BodyArea>(), repository.answers.first().limitedAreas)
    }

    @Test
    fun `önceki cevap ve figürün bedeni ekrana gelir`() = runTest {
        repository.saveAboutYou(AboutYou(Sex.MALE, birthYear = 1990, heightCm = 180, weightKg = 80.0))
        repository.saveLimitedAreas(setOf(BodyArea.NECK))

        val viewModel = LimitationsViewModel(repository)
        advanceUntilIdle()

        assertEquals(
            LimitationsUiState(sex = Sex.MALE, areas = setOf(BodyArea.NECK), isContinueEnabled = true),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `önceki hiçbiri cevabı ekrana geri gelir`() = runTest {
        repository.saveLimitedAreas(emptySet())

        val viewModel = LimitationsViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isNoneSelected)
        assertTrue(viewModel.uiState.value.isContinueEnabled)
    }

    @Test
    fun `geri dönerken verilmiş cevap da saklanır`() = runTest {
        val viewModel = LimitationsViewModel(repository)
        viewModel.onIntent(LimitationsIntent.AreaToggled(BodyArea.ELBOW))

        viewModel.onIntent(LimitationsIntent.BackClicked)
        advanceUntilIdle()

        assertEquals(setOf(BodyArea.ELBOW), repository.answers.first().limitedAreas)
    }

    @Test
    fun `geri önceki adıma döner`() = runTest {
        val viewModel = LimitationsViewModel(repository)

        viewModel.onIntent(LimitationsIntent.BackClicked)

        assertEquals(LimitationsEffect.NavigateBack, viewModel.effect.first())
    }
}
