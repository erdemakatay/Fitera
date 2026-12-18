package com.fitera.app.ui.auth.register

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.ui.components.AuthContentHorizontalPadding
import com.fitera.app.ui.components.AuthFieldHint
import com.fitera.app.ui.components.AuthFooterPrompt
import com.fitera.app.ui.components.AuthFormField
import com.fitera.app.ui.components.AuthGoogleButton
import com.fitera.app.ui.components.AuthOrDivider
import com.fitera.app.ui.components.AuthPasswordToggle
import com.fitera.app.ui.components.AuthSubmitButton
import com.fitera.app.ui.components.AuthTopBar
import com.fitera.app.ui.components.CheckMarkIcon
import com.fitera.app.ui.theme.fiteraType

// Ölçüler kullanıcının verdiği kayıt ekranı görselinden (ekran iç genişliği 346 px ≈ 393 dp, 1 px ≈ 1,136 dp).
// Giriş ekranıyla ortak bileşenler: ui/components/AuthFormComponents.kt.
private val CheckboxSize = 20.dp
private val CheckboxShape = RoundedCornerShape(4.dp)
private val ConsentTextGap = 12.dp
// Onay satırları görseldekinden biraz aşağıda ve aralıklı (kullanıcı isteği 17.12.2026: 18 → 30 dp, 16 → 24 dp, satır 16 → 18 sp).
private val ConsentTopGap = 30.dp
private val ConsentRowGap = 24.dp
private val ConsentLineHeight = 18.sp
private const val DescriptionAlpha = 0.68f
private const val ConsentTextAlpha = 0.85f

@Composable
fun RegisterRoute(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onRegistered: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToLogin by rememberUpdatedState(onNavigateToLogin)
    val currentOnRegistered by rememberUpdatedState(onRegistered)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is RegisterEffect.NavigateBack -> currentOnNavigateBack()
                is RegisterEffect.NavigateToLogin -> currentOnNavigateToLogin()
                is RegisterEffect.NavigateToLoginAfterRegistration -> currentOnRegistered()
            }
        }
    }

    RegisterScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onIntent: (RegisterIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding(),
    ) {
        AuthTopBar(onBack = { onIntent(RegisterIntent.BackClicked) })
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AuthContentHorizontalPadding),
        ) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.register_headline),
                style = MaterialTheme.fiteraType.brandHeadline,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.register_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = DescriptionAlpha),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(18.dp))
            AuthGoogleButton(onClick = { onIntent(RegisterIntent.GoogleClicked) })
            Spacer(Modifier.height(16.dp))
            AuthOrDivider()
            Spacer(Modifier.height(4.dp))
            AuthFormField(
                label = R.string.register_name_label,
                value = state.name,
                onValueChange = { onIntent(RegisterIntent.NameChanged(it)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
            )
            Spacer(Modifier.height(10.dp))
            AuthFormField(
                label = R.string.register_email_label,
                value = state.email,
                onValueChange = { onIntent(RegisterIntent.EmailChanged(it)) },
                placeholder = R.string.register_email_placeholder,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            )
            Spacer(Modifier.height(10.dp))
            AuthFormField(
                label = R.string.register_password_label,
                value = state.password,
                onValueChange = { onIntent(RegisterIntent.PasswordChanged(it)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                visualTransformation = if (state.isPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailing = {
                    AuthPasswordToggle(
                        isVisible = state.isPasswordVisible,
                        onClick = { onIntent(RegisterIntent.PasswordVisibilityToggled) },
                    )
                },
            )
            Spacer(Modifier.height(6.dp))
            AuthFieldHint(text = R.string.register_password_hint)
            Spacer(Modifier.height(ConsentTopGap))
            ConsentRow(
                text = R.string.register_terms_consent,
                checked = state.isTermsAccepted,
                onCheckboxClick = { onIntent(RegisterIntent.ConsentCheckboxClicked(LegalDocument.TERMS_AND_PRIVACY)) },
                onTextClick = { onIntent(RegisterIntent.DocumentOpened(LegalDocument.TERMS_AND_PRIVACY)) },
            )
            Spacer(Modifier.height(ConsentRowGap))
            ConsentRow(
                text = R.string.register_health_consent,
                checked = state.isHealthConsentAccepted,
                onCheckboxClick = { onIntent(RegisterIntent.ConsentCheckboxClicked(LegalDocument.HEALTH_CONSENT)) },
                onTextClick = { onIntent(RegisterIntent.DocumentOpened(LegalDocument.HEALTH_CONSENT)) },
            )
            Spacer(Modifier.height(24.dp))
        }
        AuthSubmitButton(
            text = R.string.register_submit,
            enabled = state.isSubmitEnabled,
            onClick = { onIntent(RegisterIntent.SubmitClicked) },
        )
        Spacer(Modifier.height(14.dp))
        AuthFooterPrompt(
            question = R.string.register_has_account,
            action = R.string.register_login,
            onActionClick = { onIntent(RegisterIntent.LoginClicked) },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(20.dp))
    }

    state.openDocument?.let { document ->
        LegalTextSheet(
            document = document,
            canAccept = state.hasReachedDocumentEnd,
            onScrolledToEnd = { onIntent(RegisterIntent.DocumentScrolledToEnd) },
            onAccept = { onIntent(RegisterIntent.DocumentAccepted) },
            onDismiss = { onIntent(RegisterIntent.DocumentDismissed) },
        )
    }
}

/**
 * Onay satırı. Kutuya dokunmak işaretliyse onayı kaldırır, boşsa metni açar; metne dokunmak metni her
 * durumda açar. Kutu yalnızca metin sheet'indeki "Kabul ediyorum" ile işaretlenir.
 */
@Composable
private fun ConsentRow(
    @StringRes text: Int,
    checked: Boolean,
    onCheckboxClick: () -> Unit,
    onTextClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(ConsentTextGap)) {
        Box(
            modifier = Modifier
                .size(CheckboxSize)
                .then(
                    if (checked) {
                        Modifier.background(colors.primary, CheckboxShape)
                    } else {
                        Modifier.border(1.dp, colors.outline, CheckboxShape)
                    },
                )
                .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onCheckboxClick() }),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) CheckMarkIcon(color = colors.onPrimary, size = 14.dp)
        }
        Text(
            text = stringResource(text),
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = ConsentLineHeight),
            color = colors.onSurface.copy(alpha = ConsentTextAlpha),
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onTextClick),
        )
    }
}
