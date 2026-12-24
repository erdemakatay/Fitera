package com.fitera.app.ui.onboarding.goal

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.data.model.FitnessGoal
import com.fitera.app.data.model.FitnessLevel
import com.fitera.app.data.model.TrainingPlace
import com.fitera.app.ui.components.ChoiceCard
import com.fitera.app.ui.components.ChoiceChip
import com.fitera.app.ui.components.ChoiceSegments
import com.fitera.app.ui.components.OnboardingHorizontalPadding
import com.fitera.app.ui.components.OnboardingScaffold
import com.fitera.app.ui.components.OnboardingSectionLabel

private val ContentVerticalPadding = 20.dp
private val ChoiceGap = 9.dp
private val SectionGap = 26.dp
private val SectionLabelGap = 12.dp

@Composable
fun GoalRoute(
    onNavigateBack: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GoalViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToSchedule by rememberUpdatedState(onNavigateToSchedule)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is GoalEffect.NavigateToSchedule -> currentOnNavigateToSchedule()
                is GoalEffect.NavigateBack -> currentOnNavigateBack()
            }
        }
    }

    GoalScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun GoalScreen(
    state: GoalUiState,
    onIntent: (GoalIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    OnboardingScaffold(
        step = 2,
        title = stringResource(R.string.goal_title),
        description = stringResource(R.string.goal_description),
        buttonText = stringResource(R.string.onboarding_continue),
        isButtonEnabled = state.isContinueEnabled,
        onButtonClick = { onIntent(GoalIntent.ContinueClicked) },
        onBack = { onIntent(GoalIntent.BackClicked) },
        modifier = modifier,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = OnboardingHorizontalPadding, vertical = ContentVerticalPadding),
        ) {
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(ChoiceGap)) {
                FitnessGoal.entries.forEach { goal ->
                    ChoiceCard(
                        title = stringResource(goal.title),
                        description = stringResource(goal.detail),
                        isSelected = state.goal == goal,
                        onClick = { onIntent(GoalIntent.GoalSelected(goal)) },
                    )
                }
            }
            SectionLabel(R.string.goal_level_label)
            ChoiceSegments(
                options = FitnessLevel.entries.map { stringResource(it.title) },
                selectedIndex = state.level?.ordinal,
                onSelect = { onIntent(GoalIntent.LevelSelected(FitnessLevel.entries[it])) },
            )
            SectionLabel(R.string.goal_place_label)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(ChoiceGap),
                verticalArrangement = Arrangement.spacedBy(ChoiceGap),
            ) {
                TrainingPlace.entries.forEach { place ->
                    ChoiceChip(
                        text = stringResource(place.title),
                        isSelected = place in state.places,
                        onClick = { onIntent(GoalIntent.PlaceToggled(place)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.SectionLabel(@StringRes text: Int) {
    Spacer(Modifier.height(SectionGap))
    OnboardingSectionLabel(stringResource(text))
    Spacer(Modifier.height(SectionLabelGap))
}

private val FitnessGoal.title: Int
    get() = when (this) {
        FitnessGoal.LOSE_WEIGHT -> R.string.goal_lose_weight
        FitnessGoal.GAIN_MUSCLE -> R.string.goal_gain_muscle
        FitnessGoal.CONDITIONING -> R.string.goal_conditioning
        FitnessGoal.STAY_FIT -> R.string.goal_stay_fit
    }

private val FitnessGoal.detail: Int
    get() = when (this) {
        FitnessGoal.LOSE_WEIGHT -> R.string.goal_lose_weight_detail
        FitnessGoal.GAIN_MUSCLE -> R.string.goal_gain_muscle_detail
        FitnessGoal.CONDITIONING -> R.string.goal_conditioning_detail
        FitnessGoal.STAY_FIT -> R.string.goal_stay_fit_detail
    }

private val FitnessLevel.title: Int
    get() = when (this) {
        FitnessLevel.BEGINNER -> R.string.goal_level_beginner
        FitnessLevel.INTERMEDIATE -> R.string.goal_level_intermediate
        FitnessLevel.ADVANCED -> R.string.goal_level_advanced
    }

private val TrainingPlace.title: Int
    get() = when (this) {
        TrainingPlace.GYM -> R.string.goal_place_gym
        TrainingPlace.HOME_DUMBBELLS -> R.string.goal_place_home_dumbbells
        TrainingPlace.NO_EQUIPMENT -> R.string.goal_place_no_equipment
    }
