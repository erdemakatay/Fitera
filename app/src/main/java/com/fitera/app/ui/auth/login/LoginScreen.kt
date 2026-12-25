package com.fitera.app.ui.auth.login

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.ui.components.AuthFieldHint
import com.fitera.app.ui.components.AuthFooterPrompt
import com.fitera.app.ui.components.AuthFormField
import com.fitera.app.ui.components.AuthGoogleButton
import com.fitera.app.ui.components.AuthHeroScaffold
import com.fitera.app.ui.components.AuthOrDivider
import com.fitera.app.ui.components.AuthPasswordToggle
import com.fitera.app.ui.components.AuthSubmitButton
import com.fitera.app.ui.components.AuthTextLink
import com.fitera.app.ui.components.CoachGreeting
import com.fitera.app.ui.theme.fiteraType


private val LinkEndPadding = 4.dp

@Composable
fun LoginRoute(
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateToMain: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToRegister by rememberUpdatedState(onNavigateToRegister)
    val currentOnNavigateToForgotPassword by rememberUpdatedState(onNavigateToForgotPassword)
    val currentOnNavigateToMain by rememberUpdatedState(onNavigateToMain)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LoginEffect.NavigateBack -> currentOnNavigateBack()
                is LoginEffect.NavigateToRegister -> currentOnNavigateToRegister()
                is LoginEffect.NavigateToForgotPassword -> currentOnNavigateToForgotPassword()
                is LoginEffect.NavigateToMain -> currentOnNavigateToMain()
            }
        }
    }

    LoginScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    onIntent: (LoginIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthHeroScaffold(
        onBack = { onIntent(LoginIntent.BackClicked) },
        hero = { CoachGreeting(message = R.string.login_coach_message) },
        bottomBar = {
            AuthSubmitButton(
                text = R.string.login_submit,
                enabled = state.isSubmitEnabled,
                onClick = { onIntent(LoginIntent.SubmitClicked) },
            )
            Spacer(Modifier.height(14.dp))
            AuthFooterPrompt(
                question = R.string.login_no_account,
                action = R.string.login_register,
                onActionClick = { onIntent(LoginIntent.RegisterClicked) },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.height(20.dp))
        },
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.login_headline),
            style = MaterialTheme.fiteraType.brandHeadline,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(18.dp))
        AuthGoogleButton(onClick = { onIntent(LoginIntent.GoogleClicked) })
        Spacer(Modifier.height(16.dp))
        AuthOrDivider()
        Spacer(Modifier.height(4.dp))
        AuthFormField(
            label = R.string.register_email_label,
            value = state.email,
            onValueChange = { onIntent(LoginIntent.EmailChanged(it)) },
            placeholder = R.string.register_email_placeholder,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        )
        Spacer(Modifier.height(10.dp))
        AuthFormField(
            label = R.string.register_password_label,
            value = state.password,
            onValueChange = { onIntent(LoginIntent.PasswordChanged(it)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            visualTransformation = if (state.isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailing = {
                AuthPasswordToggle(
                    isVisible = state.isPasswordVisible,
                    onClick = { onIntent(LoginIntent.PasswordVisibilityToggled) },
                )
            },
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AuthFieldHint(text = R.string.register_password_hint, modifier = Modifier.weight(1f))
            AuthTextLink(
                text = R.string.login_forgot_password,
                onClick = { onIntent(LoginIntent.ForgotPasswordClicked) },
                modifier = Modifier.padding(end = LinkEndPadding),
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}
