package com.fitera.app.ui.onboarding.aboutyou

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.ui.components.OnboardingScaffold

private const val ProgressPerQuestion = 0.05f

@Composable
fun AboutYouRoute(
    onNavigateToGoal: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AboutYouViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateToGoal by rememberUpdatedState(onNavigateToGoal)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AboutYouEffect.NavigateToGoal -> currentOnNavigateToGoal()
            }
        }
    }

    AboutYouScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun AboutYouScreen(
    state: AboutYouUiState,
    onIntent: (AboutYouIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFirstQuestion = state.question == AboutYouQuestion.SEX

    OnboardingScaffold(
        step = 1,
        progress = (state.question.ordinal + 1) * ProgressPerQuestion,
        title = stringResource(state.question.title),
        description = stringResource(state.question.description),
        buttonText = stringResource(R.string.onboarding_continue),
        isButtonEnabled = state.isContinueEnabled,
        onButtonClick = { onIntent(AboutYouIntent.ContinueClicked) },
        onBack = if (isFirstQuestion) null else ({ onIntent(AboutYouIntent.BackClicked) }),
        modifier = modifier,
    ) {
        AboutYouStage(state = state, onIntent = onIntent, modifier = Modifier.fillMaxSize())
    }
}

private val AboutYouQuestion.title: Int
    get() = when (this) {
        AboutYouQuestion.SEX -> R.string.about_you_sex_title
        AboutYouQuestion.BIRTH_YEAR -> R.string.about_you_birth_year_title
        AboutYouQuestion.HEIGHT -> R.string.about_you_height_title
        AboutYouQuestion.WEIGHT -> R.string.about_you_weight_title
    }

private val AboutYouQuestion.description: Int
    get() = when (this) {
        AboutYouQuestion.SEX -> R.string.about_you_sex_description
        AboutYouQuestion.BIRTH_YEAR -> R.string.about_you_birth_year_description
        AboutYouQuestion.HEIGHT -> R.string.about_you_height_description
        AboutYouQuestion.WEIGHT -> R.string.about_you_weight_description
    }
