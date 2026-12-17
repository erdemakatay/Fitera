package com.fitera.app.ui.auth.forgotpassword

import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ForgotPasswordViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `başlangıçta alan boştur ve bağlantı gönder pasiftir`() {
        val viewModel = ForgotPasswordViewModel()

        assertEquals(ForgotPasswordUiState(), viewModel.uiState.value)
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `geçerli e-postayla bağlantı gönder aktifleşir`() {
        val viewModel = ForgotPasswordViewModel()

        viewModel.onIntent(ForgotPasswordIntent.EmailChanged("ece@mail.com"))

        assertEquals("ece@mail.com", viewModel.uiState.value.email)
        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `geçersiz e-postayla bağlantı gönder pasif kalır`() {
        val viewModel = ForgotPasswordViewModel()

        viewModel.onIntent(ForgotPasswordIntent.EmailChanged("ece@mail"))

        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `e-posta silinince bağlantı gönder yeniden pasifleşir`() {
        val viewModel = ForgotPasswordViewModel()
        viewModel.onIntent(ForgotPasswordIntent.EmailChanged("ece@mail.com"))

        viewModel.onIntent(ForgotPasswordIntent.EmailChanged(""))

        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `e-postanın başındaki ve sonundaki boşluklar doğrulamayı bozmaz`() {
        val viewModel = ForgotPasswordViewModel()

        viewModel.onIntent(ForgotPasswordIntent.EmailChanged(" ece@mail.com  "))

        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `geri geri effect'i gönderir`() = runTest {
        val viewModel = ForgotPasswordViewModel()

        viewModel.onIntent(ForgotPasswordIntent.BackClicked)

        assertEquals(ForgotPasswordEffect.NavigateBack, viewModel.effect.first())
    }

    @Test
    fun `giriş yap giriş ekranı effect'i gönderir`() = runTest {
        val viewModel = ForgotPasswordViewModel()

        viewModel.onIntent(ForgotPasswordIntent.LoginClicked)

        assertEquals(ForgotPasswordEffect.NavigateToLogin, viewModel.effect.first())
    }
}
