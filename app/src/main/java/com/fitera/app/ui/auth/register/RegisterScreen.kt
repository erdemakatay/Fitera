package com.fitera.app.ui.auth.register

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.ui.components.BackChevronIcon
import com.fitera.app.ui.components.CheckMarkIcon
import com.fitera.app.ui.components.EyeIcon
import com.fitera.app.ui.components.FiteraLogo
import com.fitera.app.ui.components.GoogleMarkIcon
import com.fitera.app.ui.theme.fiteraType

// Ölçüler kullanıcının verdiği kayıt ekranı görselinden (ekran iç genişliği 346 px ≈ 393 dp, 1 px ≈ 1,136 dp).
private val TopBarLogoWidth = 44.dp
private val ContentHorizontalPadding = 33.dp
private val ButtonHeight = 52.dp
private val FieldHeight = 49.dp
private val FieldShape = RoundedCornerShape(12.dp)
private val FieldHorizontalPadding = 16.dp
private val FieldLabelStartPadding = 4.dp
private val CheckboxSize = 20.dp
private val CheckboxShape = RoundedCornerShape(4.dp)
private val ConsentTextGap = 12.dp
// Onay satırları görseldekinden biraz aşağıda ve aralıklı (kullanıcı isteği 17.12.2026: 18 → 30 dp, 16 → 24 dp, satır 16 → 18 sp).
private val ConsentTopGap = 30.dp
private val ConsentRowGap = 24.dp
private val ConsentLineHeight = 18.sp
private val GoogleMarkSize = 18.dp
private const val DescriptionAlpha = 0.68f
private const val ConsentTextAlpha = 0.85f
private const val DisabledContainerAlpha = 0.12f
private const val DisabledContentAlpha = 0.45f

@Composable
fun RegisterRoute(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToLogin by rememberUpdatedState(onNavigateToLogin)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is RegisterEffect.NavigateBack -> currentOnNavigateBack()
                is RegisterEffect.NavigateToLogin -> currentOnNavigateToLogin()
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
        TopBar(onBack = { onIntent(RegisterIntent.BackClicked) })
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ContentHorizontalPadding),
        ) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.register_headline),
                style = MaterialTheme.fiteraType.brandHeadline,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.register_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = DescriptionAlpha),
            )
            Spacer(Modifier.height(18.dp))
            GoogleButton(onClick = { onIntent(RegisterIntent.GoogleClicked) })
            Spacer(Modifier.height(16.dp))
            OrDivider()
            Spacer(Modifier.height(4.dp))
            FormField(
                label = R.string.register_name_label,
                value = state.name,
                onValueChange = { onIntent(RegisterIntent.NameChanged(it)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
            )
            Spacer(Modifier.height(10.dp))
            FormField(
                label = R.string.register_email_label,
                value = state.email,
                onValueChange = { onIntent(RegisterIntent.EmailChanged(it)) },
                placeholder = R.string.register_email_placeholder,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            )
            Spacer(Modifier.height(10.dp))
            FormField(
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
                    PasswordToggle(
                        isVisible = state.isPasswordVisible,
                        onClick = { onIntent(RegisterIntent.PasswordVisibilityToggled) },
                    )
                },
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.register_password_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = FieldLabelStartPadding),
            )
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
        Button(
            onClick = { onIntent(RegisterIntent.SubmitClicked) },
            enabled = state.isSubmitEnabled,
            modifier = Modifier
                .padding(horizontal = ContentHorizontalPadding)
                .fillMaxWidth()
                .height(ButtonHeight),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = DisabledContainerAlpha),
                disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = DisabledContentAlpha),
            ),
        ) {
            Text(
                text = stringResource(R.string.register_submit),
                style = MaterialTheme.fiteraType.brandButton,
            )
        }
        Spacer(Modifier.height(14.dp))
        LoginPrompt(
            onLoginClick = { onIntent(RegisterIntent.LoginClicked) },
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

@Composable
private fun TopBar(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, start = 18.dp, end = 24.dp)
            .height(48.dp),
    ) {
        val backDescription = stringResource(R.string.register_back)
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .semantics { contentDescription = backDescription },
        ) {
            BackChevronIcon(color = MaterialTheme.colorScheme.onSurface)
        }
        FiteraLogo(
            contentDescription = stringResource(R.string.app_name),
            width = TopBarLogoWidth,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun GoogleButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(ButtonHeight),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
        ),
    ) {
        GoogleMarkIcon(color = MaterialTheme.colorScheme.onSecondary, size = GoogleMarkSize)
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.register_google),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun OrDivider() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = stringResource(R.string.register_divider),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/** Etiket + tek satırlık alan. Odaklıyken kenarlık vurgu rengine geçer (tasarımdaki e-posta alanı). */
@Composable
private fun FormField(
    @StringRes label: Int,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions,
    @StringRes placeholder: Int? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val colors = MaterialTheme.colorScheme
    val labelText = stringResource(label)

    Column {
        // Medium kalınlık: 12 sp Regular ikincil renkte koyu zeminde bulanık görünüyordu (kullanıcı geri bildirimi 17.12.2026).
        Text(
            text = labelText,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(start = FieldLabelStartPadding),
        )
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(FieldHeight)
                .semantics { contentDescription = labelText },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            singleLine = true,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.surfaceContainer, FieldShape)
                        .border(1.dp, if (isFocused) colors.primary else colors.outline, FieldShape)
                        .padding(start = FieldHorizontalPadding, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = stringResource(placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        innerTextField()
                    }
                    if (trailing != null) trailing()
                }
            },
        )
    }
}

@Composable
private fun PasswordToggle(isVisible: Boolean, onClick: () -> Unit) {
    val description = stringResource(if (isVisible) R.string.register_password_hide else R.string.register_password_show)
    IconButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = description },
    ) {
        EyeIcon(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            crossed = isVisible,
            size = 20.dp,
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

@Composable
private fun LoginPrompt(onLoginClick: () -> Unit, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp)
    Row(modifier = modifier) {
        Text(
            text = stringResource(R.string.register_has_account),
            style = style,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.register_login),
            style = style,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable(onClick = onLoginClick),
        )
    }
}
