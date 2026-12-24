package com.fitera.app.ui.onboarding.limitations

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.data.model.BodyArea
import com.fitera.app.data.model.Sex
import com.fitera.app.ui.components.BodyFigure
import com.fitera.app.ui.components.BodyFigureState
import com.fitera.app.ui.components.ChoiceChip
import com.fitera.app.ui.components.OnboardingHorizontalPadding
import com.fitera.app.ui.components.OnboardingScaffold
import com.fitera.app.ui.components.bodyAreaAt
import com.fitera.app.ui.components.mix
import com.fitera.app.ui.components.spot
import kotlinx.coroutines.launch

private val FigureFootInset = 106.dp
private val FigureHeadInset = 12.dp
private const val FigureFloor = 0.7f

private val ChipHalfHeight = 22.dp
private val ChipSpacing = 50.dp
private val ChipDrop = 16.dp
private val ChipLowestDrop = 14.dp
private val NoneChipBottom = 28.dp
private const val FigureTouchWidth = 0.52f

private val LeadStart = 6.dp
private val LeadElbow = 15.dp
private const val LeadIdleAlpha = 0.55f

private class AreaLabel(val area: BodyArea, val height: Float)

private val LeftLabels = listOf(
    AreaLabel(BodyArea.SHOULDER, 0.15f),
    AreaLabel(BodyArea.LOWER_BACK, 0.40f),
    AreaLabel(BodyArea.KNEE, 0.72f),
)
private val RightLabels = listOf(
    AreaLabel(BodyArea.NECK, 0.10f),
    AreaLabel(BodyArea.ELBOW, 0.29f),
    AreaLabel(BodyArea.WRIST, 0.455f),
    AreaLabel(BodyArea.HIP, 0.65f),
)

@Composable
fun LimitationsRoute(
    onNavigateBack: () -> Unit,
    onNavigateToTheme: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LimitationsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToTheme by rememberUpdatedState(onNavigateToTheme)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LimitationsEffect.NavigateToTheme -> currentOnNavigateToTheme()
                is LimitationsEffect.NavigateBack -> currentOnNavigateBack()
            }
        }
    }

    LimitationsScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun LimitationsScreen(
    state: LimitationsUiState,
    onIntent: (LimitationsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    OnboardingScaffold(
        step = 4,
        title = stringResource(R.string.limitations_title),
        description = stringResource(R.string.limitations_description),
        buttonText = stringResource(R.string.onboarding_continue),
        isButtonEnabled = state.isContinueEnabled,
        onButtonClick = { onIntent(LimitationsIntent.ContinueClicked) },
        onBack = { onIntent(LimitationsIntent.BackClicked) },
        modifier = modifier,
    ) {
        BodyMap(state = state, onIntent = onIntent, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun BodyMap(
    state: LimitationsUiState,
    onIntent: (LimitationsIntent) -> Unit,
    modifier: Modifier = Modifier,
) = BoxWithConstraints(modifier) {
    val scope = rememberCoroutineScope()
    val maleness = when (state.sex) {
        Sex.FEMALE -> 0f
        Sex.MALE -> 1f
        null -> 0.5f
    }
    val figure = remember(maleness) { BodyFigureState(maleness) }
    val currentOnIntent by rememberUpdatedState(onIntent)

    val foot = maxHeight - FigureFootInset
    val figureHeight = foot - FigureHeadInset
    val heat = BodyArea.entries.associateWith { area ->
        animateFloatAsState(
            targetValue = if (area in state.areas) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.575f, stiffness = 170f),
            label = "heat",
        )
    }
    val relief = animateFloatAsState(
        targetValue = if (state.isNoneSelected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 60f),
        label = "relief",
    )
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, spring(dampingRatio = 0.95f, stiffness = 90f)) }

    val chipWidths = remember { mutableStateMapOf<BodyArea, Int>() }
    val chipCenters = remember(foot, figureHeight) { chipCenters(top = foot - figureHeight, height = figureHeight) }

    LeadLines(heat, reveal.asState(), chipWidths, chipCenters, maleness, foot, figureHeight)
    BodyFigure(
        state = figure,
        bounds = {
            val halfWidth = figureHeight.toPx() / 4f
            Rect(center.x - halfWidth, (foot - figureHeight).toPx(), center.x + halfWidth, foot.toPx())
        },
        floor = { FigureFloor },
        highlight = { area -> heat.getValue(area).value },
        relief = { relief.value },
        modifier = Modifier.fillMaxSize(),
    )
    AreaMarkers(heat, reveal.asState(), maleness, foot, figureHeight)

    Box(
        Modifier
            .align(Alignment.Center)
            .fillMaxWidth(FigureTouchWidth)
            .fillMaxHeight()
            .pointerInput(maleness, foot, figureHeight) {
                detectTapGestures { tap ->
                    val heightPx = figureHeight.toPx()
                    val x = (tap.x - size.width / 2f) / heightPx
                    val y = (tap.y - (foot - figureHeight).toPx()) / heightPx
                    bodyAreaAt(x, y, maleness)?.let { currentOnIntent(LimitationsIntent.AreaToggled(it)) }
                }
            },
    )
    (LeftLabels + RightLabels).forEach { label ->
        val side = if (label in LeftLabels) Alignment.TopStart else Alignment.TopEnd
        ChoiceChip(
            text = stringResource(label.area.title),
            isSelected = label.area in state.areas,
            onClick = { onIntent(LimitationsIntent.AreaToggled(label.area)) },
            modifier = Modifier
                .align(side)
                .padding(horizontal = OnboardingHorizontalPadding)
                .offset(y = chipCenters.getValue(label.area) - ChipHalfHeight)
                .onSizeChanged { chipWidths[label.area] = it.width },
        )
    }
    ChoiceChip(
        text = stringResource(R.string.limitations_none),
        isSelected = state.isNoneSelected,
        onClick = {
            if (!state.isNoneSelected) scope.launch { figure.scanTo(maleness) }
            onIntent(LimitationsIntent.NoneToggled)
        },
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = NoneChipBottom),
    )
    Text(
        text = stringResource(R.string.limitations_doctor_note),
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = OnboardingHorizontalPadding),
    )
}

private fun chipCenters(top: Dp, height: Dp): Map<BodyArea, Dp> = buildMap {
    for (labels in listOf(LeftLabels, RightLabels)) {
        var previous = -ChipSpacing
        val centers = labels.map { label ->
            max(top + height * label.height + ChipDrop, previous + ChipSpacing).also { previous = it }
        }.toMutableList()
        var limit = top + height + ChipLowestDrop
        for (i in centers.indices.reversed()) {
            centers[i] = min(centers[i], limit)
            limit = centers[i] - ChipSpacing
        }
        labels.forEachIndexed { i, label -> put(label.area, centers[i]) }
    }
}

@Composable
private fun LeadLines(
    heat: Map<BodyArea, State<Float>>,
    reveal: State<Float>,
    chipWidths: Map<BodyArea, Int>,
    chipCenters: Map<BodyArea, Dp>,
    maleness: Float,
    foot: Dp,
    figureHeight: Dp,
) {
    val idleColor = MaterialTheme.colorScheme.onSurfaceVariant
    val activeColor = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxSize()) {
        for (labels in listOf(LeftLabels, RightLabels)) {
            val side = if (labels === LeftLabels) -1f else 1f
            for (label in labels) {
                val chipWidth = chipWidths[label.area] ?: continue
                val active = heat.getValue(label.area).value.coerceIn(0f, 1f)
                val chipEdge = size.width / 2f + side * (size.width / 2f - OnboardingHorizontalPadding.toPx() - chipWidth)
                val y = chipCenters.getValue(label.area).toPx()
                val spot = label.area.spot
                val target = Offset(
                    x = center.x + side * spot.x(maleness) * figureHeight.toPx(),
                    y = (foot - figureHeight).toPx() + spot.y * figureHeight.toPx(),
                )
                val color = lerp(idleColor, activeColor, active)
                    .copy(alpha = reveal.value.coerceIn(0f, 1f) * mix(LeadIdleAlpha, 1f, active))
                val elbow = Offset(chipEdge - side * LeadElbow.toPx(), y)
                drawLine(color, Offset(chipEdge - side * LeadStart.toPx(), y), elbow, strokeWidth = 1.dp.toPx())
                drawLine(color, elbow, target, strokeWidth = 1.dp.toPx())
            }
        }
    }
}

@Composable
private fun AreaMarkers(
    heat: Map<BodyArea, State<Float>>,
    reveal: State<Float>,
    maleness: Float,
    foot: Dp,
    figureHeight: Dp,
) {
    val colors = MaterialTheme.colorScheme
    Canvas(Modifier.fillMaxSize()) {
        val alpha = reveal.value.coerceIn(0f, 1f)
        for (area in BodyArea.entries) {
            val active = heat.getValue(area).value.coerceIn(0f, 1f)
            val spotX = area.spot.x(maleness) * figureHeight.toPx()
            val y = (foot - figureHeight).toPx() + area.spot.y * figureHeight.toPx()
            for (x in if (spotX == 0f) CenterOnly else BothSides) {
                val position = Offset(center.x + x * spotX, y)
                drawCircle(colors.background.copy(alpha = alpha), mix(5.5f, 7.5f, active).dp.toPx(), position)
                val color = lerp(colors.onSurface, colors.primary, active)
                drawCircle(color.copy(alpha = alpha), mix(2.4f, 4.4f, active).dp.toPx(), position)
            }
        }
    }
}

private val CenterOnly = floatArrayOf(0f)
private val BothSides = floatArrayOf(-1f, 1f)

private val BodyArea.title: Int
    get() = when (this) {
        BodyArea.SHOULDER -> R.string.limitations_shoulder
        BodyArea.LOWER_BACK -> R.string.limitations_lower_back
        BodyArea.KNEE -> R.string.limitations_knee
        BodyArea.NECK -> R.string.limitations_neck
        BodyArea.ELBOW -> R.string.limitations_elbow
        BodyArea.WRIST -> R.string.limitations_wrist
        BodyArea.HIP -> R.string.limitations_hip
    }
