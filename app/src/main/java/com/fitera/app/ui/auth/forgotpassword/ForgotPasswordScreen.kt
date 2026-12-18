package com.fitera.app.ui.auth.forgotpassword

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.ui.components.AuthFooterPrompt
import com.fitera.app.ui.components.AuthFormField
import com.fitera.app.ui.components.AuthHeroScaffold
import com.fitera.app.ui.components.AuthSubmitButton
import com.fitera.app.ui.components.CoachGreeting
import com.fitera.app.ui.theme.fiteraType



@Composable
fun ForgotPasswordRoute(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToLogin by rememberUpdatedState(onNavigateToLogin)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ForgotPasswordEffect.NavigateBack -> currentOnNavigateBack()
                is ForgotPasswordEffect.NavigateToLogin -> currentOnNavigateToLogin()
            }
        }
    }

    ForgotPasswordScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun ForgotPasswordScreen(
    state: ForgotPasswordUiState,
    onIntent: (ForgotPasswordIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AuthHeroScaffold(
        onBack = { onIntent(ForgotPasswordIntent.BackClicked) },
        hero = { CoachGreeting(message = R.string.forgot_password_coach_message) },
        bottomBar = {
            AuthSubmitButton(
                text = R.string.forgot_password_submit,
                enabled = state.isSubmitEnabled,
                onClick = { onIntent(ForgotPasswordIntent.SubmitClicked) },
            )
            Spacer(Modifier.height(14.dp))
            AuthFooterPrompt(
                question = R.string.forgot_password_remembered,
                action = R.string.register_login,
                onActionClick = { onIntent(ForgotPasswordIntent.LoginClicked) },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.height(20.dp))
        },
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.forgot_password_headline),
            style = MaterialTheme.fiteraType.brandHeadline,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(18.dp))
        AuthFormField(
            label = R.string.register_email_label,
            value = state.email,
            onValueChange = { onIntent(ForgotPasswordIntent.EmailChanged(it)) },
            placeholder = R.string.register_email_placeholder,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
        )
        Spacer(Modifier.height(24.dp))
    }
}
