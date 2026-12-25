package com.fitera.app.ui.auth.login

import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `başlangıçta form boştur ve giriş yap pasiftir`() {
        val viewModel = LoginViewModel()

        assertEquals(LoginUiState(), viewModel.uiState.value)
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `geçerli e-posta ve en az 8 karakterlik şifreyle giriş yap aktifleşir`() {
        val viewModel = LoginViewModel()

        viewModel.onIntent(LoginIntent.EmailChanged("ece@mail.com"))
        viewModel.onIntent(LoginIntent.PasswordChanged("12345678"))

        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `8 karakterden kısa şifreyle giriş yap pasif kalır`() {
        val viewModel = LoginViewModel()

        viewModel.onIntent(LoginIntent.EmailChanged("ece@mail.com"))
        viewModel.onIntent(LoginIntent.PasswordChanged("1234567"))

        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `geçersiz e-postayla giriş yap pasif kalır`() {
        val viewModel = LoginViewModel()

        viewModel.onIntent(LoginIntent.EmailChanged("ece@mail"))
        viewModel.onIntent(LoginIntent.PasswordChanged("12345678"))

        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `e-postanın başındaki ve sonundaki boşluklar doğrulamayı bozmaz`() {
        val viewModel = LoginViewModel()

        viewModel.onIntent(LoginIntent.EmailChanged("  ece@mail.com "))
        viewModel.onIntent(LoginIntent.PasswordChanged("12345678"))

        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `şifre görünürlüğü değiştirilebilir`() {
        val viewModel = LoginViewModel()

        viewModel.onIntent(LoginIntent.PasswordVisibilityToggled)
        assertTrue(viewModel.uiState.value.isPasswordVisible)

        viewModel.onIntent(LoginIntent.PasswordVisibilityToggled)
        assertFalse(viewModel.uiState.value.isPasswordVisible)
    }

    @Test
    fun `geri geri effect'i gönderir`() = runTest {
        val viewModel = LoginViewModel()

        viewModel.onIntent(LoginIntent.BackClicked)

        assertEquals(LoginEffect.NavigateBack, viewModel.effect.first())
    }

    @Test
    fun `kayıt ol kayıt ekranı effect'i gönderir`() = runTest {
        val viewModel = LoginViewModel()

        viewModel.onIntent(LoginIntent.RegisterClicked)

        assertEquals(LoginEffect.NavigateToRegister, viewModel.effect.first())
    }

    @Test
    fun `şifremi unuttum ilgili effect'i gönderir`() = runTest {
        val viewModel = LoginViewModel()

        viewModel.onIntent(LoginIntent.ForgotPasswordClicked)

        assertEquals(LoginEffect.NavigateToForgotPassword, viewModel.effect.first())
    }

    @Test
    fun `geçerli formla giriş yap ana sayfayı açar`() = runTest {
        val viewModel = LoginViewModel()
        viewModel.onIntent(LoginIntent.EmailChanged("ece@mail.com"))
        viewModel.onIntent(LoginIntent.PasswordChanged("12345678"))

        viewModel.onIntent(LoginIntent.SubmitClicked)

        assertEquals(LoginEffect.NavigateToMain, viewModel.effect.first())
    }

    @Test
    fun `geçersiz formla giriş yap yönlendirmez`() = runTest {
        val viewModel = LoginViewModel()
        viewModel.onIntent(LoginIntent.EmailChanged("ece@mail.com"))
        viewModel.onIntent(LoginIntent.PasswordChanged("1234567"))

        viewModel.onIntent(LoginIntent.SubmitClicked)
        viewModel.onIntent(LoginIntent.BackClicked)

        assertEquals(LoginEffect.NavigateBack, viewModel.effect.first())
    }
}
