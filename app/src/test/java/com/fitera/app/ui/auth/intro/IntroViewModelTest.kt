package com.fitera.app.ui.auth.intro

import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class IntroViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `başlangıç durumu 3 adımın ilkini gösterir`() {
        val viewModel = IntroViewModel()

        assertEquals(IntroUiState(pageCount = 3, currentPage = 0), viewModel.uiState.value)
    }

    @Test
    fun `atla kayıt ekranına geçiş effect'i gönderir ve adımı değiştirmez`() = runTest {
        val viewModel = IntroViewModel()

        viewModel.onIntent(IntroIntent.SkipClicked)

        assertEquals(IntroEffect.NavigateToRegister, viewModel.effect.first())
        assertEquals(0, viewModel.uiState.value.currentPage)
    }

    @Test
    fun `birincil buton son adıma kadar adımı ilerletir`() {
        val viewModel = IntroViewModel()

        viewModel.onIntent(IntroIntent.PrimaryClicked)
        assertEquals(1, viewModel.uiState.value.currentPage)

        viewModel.onIntent(IntroIntent.PrimaryClicked)
        assertEquals(2, viewModel.uiState.value.currentPage)
    }

    @Test
    fun `son adımda birincil buton kayıt ekranına geçiş effect'i gönderir`() = runTest {
        val viewModel = IntroViewModel()
        repeat(2) { viewModel.onIntent(IntroIntent.PrimaryClicked) }

        viewModel.onIntent(IntroIntent.PrimaryClicked)

        assertEquals(IntroEffect.NavigateToRegister, viewModel.effect.first())
        assertEquals(2, viewModel.uiState.value.currentPage)
    }

    @Test
    fun `kaydırma adımı değiştirir, ileri ve geri`() {
        val viewModel = IntroViewModel()

        viewModel.onIntent(IntroIntent.PageChanged(2))
        assertEquals(2, viewModel.uiState.value.currentPage)

        viewModel.onIntent(IntroIntent.PageChanged(1))
        assertEquals(1, viewModel.uiState.value.currentPage)
    }

    @Test
    fun `kaydırma adım aralığının dışına çıkmaz`() {
        val viewModel = IntroViewModel()

        viewModel.onIntent(IntroIntent.PageChanged(5))
        assertEquals(2, viewModel.uiState.value.currentPage)

        viewModel.onIntent(IntroIntent.PageChanged(-1))
        assertEquals(0, viewModel.uiState.value.currentPage)
    }

    @Test
    fun `kaydırmadan sonra birincil buton bulunduğu adımdan ilerler`() {
        val viewModel = IntroViewModel()
        viewModel.onIntent(IntroIntent.PageChanged(1))

        viewModel.onIntent(IntroIntent.PrimaryClicked)

        assertEquals(2, viewModel.uiState.value.currentPage)
    }
}
