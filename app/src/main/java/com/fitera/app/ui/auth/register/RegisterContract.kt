package com.fitera.app.ui.auth.register

/** Kayıt ekranında onaylanması gereken metinler. Her biri tam boy sheet'te okunup kabul edilir. */
enum class LegalDocument {
    /** Kullanım koşulları + KVKK aydınlatma metni (tek sheet). */
    TERMS_AND_PRIVACY,

    /** Sağlık verilerinin işlenmesine açık rıza metni. */
    HEALTH_CONSENT,
}

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isTermsAccepted: Boolean = false,
    val isHealthConsentAccepted: Boolean = false,
    /** Açık olan metin sheet'i; `null` ise sheet kapalı. */
    val openDocument: LegalDocument? = null,
    /** Açık metin sonuna kadar kaydırıldı mı? "Kabul ediyorum" yalnızca bu durumda aktif. */
    val hasReachedDocumentEnd: Boolean = false,
    val isSubmitEnabled: Boolean = false,
)

sealed interface RegisterIntent {
    data class NameChanged(val value: String) : RegisterIntent

    data class EmailChanged(val value: String) : RegisterIntent

    data class PasswordChanged(val value: String) : RegisterIntent

    data object PasswordVisibilityToggled : RegisterIntent

    /** Onay kutusuna dokunuldu: işaretliyse onay kalkar, değilse metin açılır. */
    data class ConsentCheckboxClicked(val document: LegalDocument) : RegisterIntent

    /** Onay satırının metnine dokunuldu: metin her durumda açılır. */
    data class DocumentOpened(val document: LegalDocument) : RegisterIntent

    data object DocumentScrolledToEnd : RegisterIntent

    data object DocumentAccepted : RegisterIntent

    data object DocumentDismissed : RegisterIntent

    data object GoogleClicked : RegisterIntent

    data object SubmitClicked : RegisterIntent

    data object LoginClicked : RegisterIntent

    data object BackClicked : RegisterIntent
}

sealed interface RegisterEffect {
    data object NavigateBack : RegisterEffect

    data object NavigateToLogin : RegisterEffect
}
