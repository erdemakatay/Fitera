package com.fitera.app.ui.onboarding.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.data.model.AppTheme
import com.fitera.app.ui.components.ChoiceCard
import com.fitera.app.ui.components.OnboardingHorizontalPadding
import com.fitera.app.ui.components.OnboardingScaffold
import com.fitera.app.ui.components.PlayIcon
import com.fitera.app.ui.components.SharedPart
import com.fitera.app.ui.components.sharedPart
import com.fitera.app.ui.theme.FiteraTheme

private val ContentVerticalPadding = 20.dp
private val CardGap = 9.dp
private val CardMinHeight = 64.dp

private val SwatchSize = 20.dp
private val SwatchOverlap = 7.dp
private val SwatchGap = 2.dp
private val SwatchesEndGap = 14.dp
private const val SwatchRingAlpha = 0.13f

private val PreviewTopGap = 24.dp
private val PreviewShape = RoundedCornerShape(24.dp)
private val PlayButtonSize = 53.dp
private val ProgressHeight = 3.dp
private const val PreviewProgress = 0.54f
private val NarrowWidth = 390.dp

@Composable
fun ThemeRoute(
    onNavigateBack: () -> Unit,
    onNavigateToMain: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ThemeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToMain by rememberUpdatedState(onNavigateToMain)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ThemeEffect.NavigateToMain -> currentOnNavigateToMain()
                is ThemeEffect.NavigateBack -> currentOnNavigateBack()
            }
        }
    }

    ThemeScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun ThemeScreen(
    state: ThemeUiState,
    onIntent: (ThemeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    val endPadding = with(LocalDensity.current) { ContentVerticalPadding.roundToPx() }
    val isPreviewVisible by remember(scroll, endPadding) {
        derivedStateOf { scroll.maxValue - scroll.value <= endPadding }
    }
    OnboardingScaffold(
        step = 5,
        title = stringResource(R.string.theme_title),
        description = stringResource(R.string.theme_description),
        buttonText = stringResource(R.string.theme_start),
        isButtonEnabled = true,
        onButtonClick = { onIntent(ThemeIntent.StartClicked) },
        onBack = { onIntent(ThemeIntent.BackClicked) },
        modifier = modifier,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = OnboardingHorizontalPadding, vertical = ContentVerticalPadding),
        ) {
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(CardGap)) {
                AppTheme.entries.forEach { theme ->
                    ChoiceCard(
                        title = stringResource(theme.title),
                        description = stringResource(theme.detail),
                        isSelected = state.selectedTheme == theme,
                        onClick = { onIntent(ThemeIntent.ThemeSelected(theme)) },
                        minHeight = CardMinHeight,
                        leading = { ThemeSwatches(theme) },
                    )
                }
            }
            Spacer(Modifier.height(PreviewTopGap))
            WorkoutPreview(isFullyVisible = isPreviewVisible)
        }
    }
}

@Composable
private fun ThemeSwatches(theme: AppTheme) {
    val ring = MaterialTheme.colorScheme.onSurface.copy(alpha = SwatchRingAlpha)
    FiteraTheme(theme) {
        val colors = MaterialTheme.colorScheme
        val swatches = listOf(colors.background, colors.primary, colors.onBackground)
        val step = SwatchSize - SwatchOverlap
        Canvas(
            Modifier
                .padding(end = SwatchesEndGap)
                .size(width = SwatchSize + step * (swatches.size - 1), height = SwatchSize)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            val radius = size.height / 2f
            swatches.forEachIndexed { index, color ->
                val center = Offset(radius + step.toPx() * index, radius)
                drawCircle(Color.Black, radius + SwatchGap.toPx(), center, blendMode = BlendMode.Clear)
                drawCircle(color, radius, center)
                drawCircle(ring, radius - 0.5.dp.toPx(), center, style = Stroke(1.dp.toPx()))
            }
        }
    }
}

@Composable
private fun WorkoutPreview(isFullyVisible: Boolean) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val isNarrow = LocalWindowInfo.current.containerDpSize.width < NarrowWidth
    Column(
        Modifier
            .fillMaxWidth()
            .sharedPart(SharedPart.WORKOUT_CARD, isEnabled = isFullyVisible)
            .background(colors.surfaceContainer, PreviewShape)
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 22.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.theme_preview_label),
                style = typography.labelMedium.copy(
                    fontSize = if (isNarrow) 10.sp else 11.sp,
                    letterSpacing = if (isNarrow) 0.3.sp else 1.35.sp,
                ),
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.theme_preview_day),
                style = typography.bodySmall.copy(fontSize = 13.sp),
                color = colors.primary,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 10.dp, bottom = 16.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.theme_preview_workout),
                    style = typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 36.sp),
                    color = colors.onSurface,
                )
                Text(
                    text = stringResource(R.string.theme_preview_workout_detail),
                    style = typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(PlayButtonSize)
                    .sharedPart(SharedPart.WORKOUT_BUTTON, isEnabled = isFullyVisible)
                    .background(colors.inverseSurface, CircleShape),
            ) {
                PlayIcon(color = colors.inverseOnSurface)
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(ProgressHeight)
                .background(colors.surfaceContainerHighest, CircleShape),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(PreviewProgress)
                    .background(colors.primary, CircleShape),
            )
        }
    }
}

private val AppTheme.title: Int
    get() = when (this) {
        AppTheme.ONYX -> R.string.theme_onyx
        AppTheme.GRAFIT -> R.string.theme_grafit
        AppTheme.ADACAYI -> R.string.theme_adacayi
        AppTheme.KUM -> R.string.theme_kum
    }

private val AppTheme.detail: Int
    get() = when (this) {
        AppTheme.ONYX -> R.string.theme_onyx_detail
        AppTheme.GRAFIT -> R.string.theme_grafit_detail
        AppTheme.ADACAYI -> R.string.theme_adacayi_detail
        AppTheme.KUM -> R.string.theme_kum_detail
    }
