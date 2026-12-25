package com.fitera.app.ui.auth.register

import com.fitera.app.data.profile.InMemoryProfileRepository
import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profileRepository = InMemoryProfileRepository()

    @Test
    fun `başlangıçta form boştur ve kayıt ol pasiftir`() {
        val viewModel = RegisterViewModel(profileRepository)

        assertEquals(RegisterUiState(), viewModel.uiState.value)
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `boş onay kutusuna dokunmak metni açar, kutuyu işaretlemez`() {
        val viewModel = RegisterViewModel(profileRepository)

        viewModel.onIntent(RegisterIntent.ConsentCheckboxClicked(LegalDocument.TERMS_AND_PRIVACY))

        val state = viewModel.uiState.value
        assertEquals(LegalDocument.TERMS_AND_PRIVACY, state.openDocument)
        assertFalse(state.isTermsAccepted)
        assertFalse(state.hasReachedDocumentEnd)
    }

    @Test
    fun `metin sonuna kaydırılmadan kabul edilemez`() {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.onIntent(RegisterIntent.DocumentOpened(LegalDocument.TERMS_AND_PRIVACY))

        viewModel.onIntent(RegisterIntent.DocumentAccepted)

        val state = viewModel.uiState.value
        assertFalse(state.isTermsAccepted)
        assertEquals(LegalDocument.TERMS_AND_PRIVACY, state.openDocument)
    }

    @Test
    fun `sonuna kaydırılıp kabul edilen metin onaylanır ve sheet kapanır`() {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.onIntent(RegisterIntent.DocumentOpened(LegalDocument.HEALTH_CONSENT))

        viewModel.onIntent(RegisterIntent.DocumentScrolledToEnd)
        viewModel.onIntent(RegisterIntent.DocumentAccepted)

        val state = viewModel.uiState.value
        assertTrue(state.isHealthConsentAccepted)
        assertFalse(state.isTermsAccepted)
        assertNull(state.openDocument)
        assertFalse(state.hasReachedDocumentEnd)
    }

    @Test
    fun `sheet kapatılırsa onay verilmez ve okuma durumu sıfırlanır`() {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.onIntent(RegisterIntent.DocumentOpened(LegalDocument.TERMS_AND_PRIVACY))
        viewModel.onIntent(RegisterIntent.DocumentScrolledToEnd)

        viewModel.onIntent(RegisterIntent.DocumentDismissed)
        viewModel.onIntent(RegisterIntent.DocumentOpened(LegalDocument.TERMS_AND_PRIVACY))

        val state = viewModel.uiState.value
        assertFalse(state.isTermsAccepted)
        assertFalse(state.hasReachedDocumentEnd)
    }

    @Test
    fun `işaretli onay kutusuna dokunmak onayı kaldırır`() {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.acceptDocument(LegalDocument.TERMS_AND_PRIVACY)

        viewModel.onIntent(RegisterIntent.ConsentCheckboxClicked(LegalDocument.TERMS_AND_PRIVACY))

        assertFalse(viewModel.uiState.value.isTermsAccepted)
        assertNull(viewModel.uiState.value.openDocument)
    }

    @Test
    fun `geçerli alanlar ve iki onayla kayıt ol aktif olur`() {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.fillValidForm()
        assertFalse(viewModel.uiState.value.isSubmitEnabled)

        viewModel.acceptDocument(LegalDocument.TERMS_AND_PRIVACY)
        assertFalse(viewModel.uiState.value.isSubmitEnabled)

        viewModel.acceptDocument(LegalDocument.HEALTH_CONSENT)
        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `8 karakterden kısa şifre ve geçersiz e-posta kayıt olu pasif tutar`() {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.fillValidForm()
        viewModel.acceptDocument(LegalDocument.TERMS_AND_PRIVACY)
        viewModel.acceptDocument(LegalDocument.HEALTH_CONSENT)

        viewModel.onIntent(RegisterIntent.PasswordChanged("1234567"))
        assertFalse(viewModel.uiState.value.isSubmitEnabled)

        viewModel.onIntent(RegisterIntent.PasswordChanged("12345678"))
        viewModel.onIntent(RegisterIntent.EmailChanged("ornek@mail"))
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `onay kaldırılınca kayıt ol pasifleşir`() {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.fillValidForm()
        viewModel.acceptDocument(LegalDocument.TERMS_AND_PRIVACY)
        viewModel.acceptDocument(LegalDocument.HEALTH_CONSENT)

        viewModel.onIntent(RegisterIntent.ConsentCheckboxClicked(LegalDocument.HEALTH_CONSENT))

        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `şifre görünürlüğü değişir`() {
        val viewModel = RegisterViewModel(profileRepository)

        viewModel.onIntent(RegisterIntent.PasswordVisibilityToggled)

        assertTrue(viewModel.uiState.value.isPasswordVisible)
    }

    @Test
    fun `geri geri effect'i gönderir`() = runTest {
        val viewModel = RegisterViewModel(profileRepository)

        viewModel.onIntent(RegisterIntent.BackClicked)

        assertEquals(RegisterEffect.NavigateBack, viewModel.effect.first())
    }

    @Test
    fun `giriş yap giriş ekranı effect'i gönderir`() = runTest {
        val viewModel = RegisterViewModel(profileRepository)

        viewModel.onIntent(RegisterIntent.LoginClicked)

        assertEquals(RegisterEffect.NavigateToLogin, viewModel.effect.first())
    }

    @Test
    fun `geçerli formla kayıt ol ilk kurulumu açar`() = runTest {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.fillValidForm()
        viewModel.acceptDocument(LegalDocument.TERMS_AND_PRIVACY)
        viewModel.acceptDocument(LegalDocument.HEALTH_CONSENT)

        viewModel.onIntent(RegisterIntent.SubmitClicked)

        assertEquals(RegisterEffect.NavigateToOnboarding, viewModel.effect.first())
    }

    @Test
    fun `geçersiz formla kayıt ol yönlendirmez`() = runTest {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.fillValidForm()

        viewModel.onIntent(RegisterIntent.SubmitClicked)
        viewModel.onIntent(RegisterIntent.BackClicked)

        assertEquals(RegisterEffect.NavigateBack, viewModel.effect.first())
    }

    @Test
    fun `geçerli formla kayıt olunca ad boşlukları atılarak saklanır`() = runTest {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.fillValidForm()
        viewModel.onIntent(RegisterIntent.NameChanged("  Ece "))
        viewModel.acceptDocument(LegalDocument.TERMS_AND_PRIVACY)
        viewModel.acceptDocument(LegalDocument.HEALTH_CONSENT)

        viewModel.onIntent(RegisterIntent.SubmitClicked)
        viewModel.effect.first()

        assertEquals("Ece", profileRepository.name.first())
    }

    @Test
    fun `geçersiz formla kayıt ol adı saklamaz`() = runTest {
        val viewModel = RegisterViewModel(profileRepository)
        viewModel.fillValidForm()

        viewModel.onIntent(RegisterIntent.SubmitClicked)
        viewModel.onIntent(RegisterIntent.BackClicked)
        viewModel.effect.first()

        assertNull(profileRepository.name.first())
    }

    private fun RegisterViewModel.fillValidForm() {
        onIntent(RegisterIntent.NameChanged("Ece"))
        onIntent(RegisterIntent.EmailChanged("ornek@mail.com"))
        onIntent(RegisterIntent.PasswordChanged("12345678"))
    }

    private fun RegisterViewModel.acceptDocument(document: LegalDocument) {
        onIntent(RegisterIntent.DocumentOpened(document))
        onIntent(RegisterIntent.DocumentScrolledToEnd)
        onIntent(RegisterIntent.DocumentAccepted)
    }
}
