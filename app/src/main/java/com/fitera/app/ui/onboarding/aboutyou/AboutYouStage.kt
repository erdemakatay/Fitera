package com.fitera.app.ui.onboarding.aboutyou

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.fitera.app.R
import com.fitera.app.data.model.Sex
import com.fitera.app.ui.components.BodyFigure
import com.fitera.app.ui.components.BodyFigureState
import com.fitera.app.ui.components.ChoiceSegments
import com.fitera.app.ui.components.CurvedRuler
import com.fitera.app.ui.components.CurvedRulerStep
import com.fitera.app.ui.components.OnboardingEnterEasing
import com.fitera.app.ui.components.OnboardingEnterMillis
import com.fitera.app.ui.components.OnboardingHorizontalPadding
import com.fitera.app.ui.components.ScrollPickerState
import com.fitera.app.ui.components.StraightRuler
import com.fitera.app.ui.components.StraightRulerStep
import com.fitera.app.ui.components.WheelPicker
import com.fitera.app.ui.components.mix
import com.fitera.app.ui.components.rememberScrollPickerState
import com.fitera.app.ui.components.scrollPicker
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sin

private val ChoosingFootInset = 96.dp
private val ChoosingHeadInset = 6.dp
private val StandingFootInset = 34.dp
private val TallestHeadInset = 26.dp
private const val WeightZoom = 0.9f
private const val PoseDamping = 0.95f
private const val PoseStiffness = 110f

private val FullMorphDistance = 170.dp
private const val MorphFlingSeconds = 0.12f

private val SegmentsBottomInset = 4.dp
private val RulerPointerGap = 16.dp
private val HeightReadoutEnd = 92.dp
private val HeightReadoutRise = 70.dp
private val HeightReadoutSize = 60.dp
private val WeightReadoutEnd = 83.dp
private val WeightReadoutRise = 30.dp
private val WeightReadoutMaxSize = 50.dp
private const val WeightReadoutWidthShare = 0.124f
private val ReadoutUnitGap = 6.dp
private const val WeightPointerDrop = 0.062f

private val YearWheelWidth = 210.dp
private val YearWheelEnd = 8.dp
private val YearWheelMaxHeight = 340.dp
private const val YearWheelHeightShare = 0.6f
private const val YearWheelCenterShare = 0.46f
private val YearItemHeight = 66.dp
private val YearTextSize = 58.dp
private val AgeOverlap = 12.dp
private val EnterSlide = 18.dp
private const val ExitMillis = 120

private const val HintOffsetShare = 0.29f
private const val HintHeightShare = 0.52f
private const val HintMillis = 500f
private val HintHalfWidth = 4.dp
private val HintHalfHeight = 8.dp
private val HintStrokeWidth = 1.6.dp

@Composable
internal fun AboutYouStage(
    state: AboutYouUiState,
    onIntent: (AboutYouIntent) -> Unit,
    modifier: Modifier = Modifier,
) = BoxWithConstraints(modifier) {
    val scope = rememberCoroutineScope()
    val figure = remember { BodyFigureState(state.sex?.maleness) }
    var isDraggingFigure by remember { mutableStateOf(false) }
    val currentOnIntent by rememberUpdatedState(onIntent)

    val year = rememberScrollPickerState(
        index = state.birthYear - state.birthYears.first,
        lastIndex = state.birthYears.last - state.birthYears.first,
        onIndexChange = { onIntent(AboutYouIntent.BirthYearChanged(state.birthYears.first + it)) },
    )
    val height = rememberScrollPickerState(
        index = state.heightCm - HeightRangeCm.first,
        lastIndex = HeightRangeCm.last - HeightRangeCm.first,
        onIndexChange = { onIntent(AboutYouIntent.HeightChanged(HeightRangeCm.first + it)) },
    )
    val weight = rememberScrollPickerState(
        index = ((state.weightKg - WeightRangeKg.first) * WeightStepsPerKg).roundToInt(),
        lastIndex = (WeightRangeKg.last - WeightRangeKg.first) * WeightStepsPerKg,
        onIndexChange = { index ->
            if (index % WeightStepsPerKg == 0) figure.ripple()
            onIntent(AboutYouIntent.WeightChanged(WeightRangeKg.first + index / WeightStepsPerKg.toDouble()))
        },
    )

    val pose = rememberStagePose(
        question = state.question,
        stageSize = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat()),
        height = height,
    )
    val mass = animateFloatAsState(state.bodyMass, spring(dampingRatio = 0.91f, stiffness = 120f), label = "mass")
    val hasBody = state.sex != null || isDraggingFigure
    val presence = animateVisibility(
        when {
            state.question == AboutYouQuestion.BIRTH_YEAR -> 0.6f
            hasBody -> 1f
            else -> 0.72f
        },
    )
    val floor = animateVisibility(
        when (state.question) {
            AboutYouQuestion.SEX -> if (hasBody) 1f else 0.45f
            AboutYouQuestion.BIRTH_YEAR, AboutYouQuestion.HEIGHT -> 0.6f
            AboutYouQuestion.WEIGHT -> 1f
        },
    )

    BodyFigure(
        state = figure,
        bounds = { pose.figure },
        mass = { mass.value },
        presence = { presence.value },
        floor = { floor.value },
        modifier = Modifier.fillMaxSize(),
    )
    DragHint(
        isVisible = state.question == AboutYouQuestion.SEX && !hasBody,
        figure = figure,
        pose = pose,
    )

    if (state.question == AboutYouQuestion.SEX) {
        val fullMorph = with(LocalDensity.current) { FullMorphDistance.toPx() }
        Box(
            Modifier
                .fillMaxSize()
                .draggable(
                    state = rememberDraggableState { delta ->
                        scope.launch { figure.dragTo(figure.maleness + delta / fullMorph) }
                    },
                    orientation = Orientation.Horizontal,
                    onDragStarted = { isDraggingFigure = true },
                    onDragStopped = { velocity ->
                        val released = figure.maleness + velocity * MorphFlingSeconds / fullMorph
                        val sex = if (released > 0.5f) Sex.MALE else Sex.FEMALE
                        isDraggingFigure = false
                        onIntent(AboutYouIntent.SexSelected(sex))
                        figure.settleAt(sex.maleness)
                    },
                )
                .pointerInput(state.sex) {
                    detectTapGestures {
                        val sex = if (state.sex == Sex.FEMALE) Sex.MALE else Sex.FEMALE
                        currentOnIntent(AboutYouIntent.SexSelected(sex))
                        scope.launch { figure.scanTo(sex.maleness) }
                    }
                },
        )
    }

    HeightPicker(state = state, picker = height, pose = pose)
    WeightPicker(state = state, picker = weight, pose = pose, stageWidth = maxWidth)

    val stageHeight = maxHeight
    QuestionContent(
        isVisible = state.question == AboutYouQuestion.BIRTH_YEAR,
        modifier = Modifier.align(Alignment.TopEnd),
    ) {
        BirthYearPicker(state = state, picker = year, stageHeight = stageHeight)
    }
    QuestionContent(
        isVisible = state.question == AboutYouQuestion.SEX,
        modifier = Modifier.align(Alignment.BottomCenter),
    ) {
        ChoiceSegments(
            options = Sex.entries.map { sex ->
                when (sex) {
                    Sex.FEMALE -> stringResource(R.string.about_you_sex_female)
                    Sex.MALE -> stringResource(R.string.about_you_sex_male)
                }
            },
            selectedIndex = state.sex?.ordinal,
            onSelect = { index ->
                val sex = Sex.entries[index]
                onIntent(AboutYouIntent.SexSelected(sex))
                scope.launch { figure.scanTo(sex.maleness) }
            },
            dragPosition = { if (isDraggingFigure) figure.maleness else null },
            modifier = Modifier
                .padding(horizontal = OnboardingHorizontalPadding)
                .padding(bottom = SegmentsBottomInset),
        )
    }
}

private val Sex.maleness: Float
    get() = if (this == Sex.MALE) 1f else 0f

private class StagePose(
    private val stageSize: Size,
    private val density: Density,
    private val standing: State<Float>,
    private val centerShare: State<Float>,
    private val zoom: State<Float>,
    private val height: ScrollPickerState,
) {
    val figure: Rect
        get() = with(density) {
            val choosingFoot = stageSize.height - ChoosingFootInset.toPx()
            val standingFoot = stageSize.height - StandingFootInset.toPx()
            val heightShare = (HeightRangeCm.first + height.position) / HeightRangeCm.last
            val standingHeight = (standingFoot - TallestHeadInset.toPx()) * heightShare * zoom.value
            val foot = mix(choosingFoot, standingFoot, standing.value)
            val bodyHeight = mix(choosingFoot - ChoosingHeadInset.toPx(), standingHeight, standing.value)
            val centerX = stageSize.width * centerShare.value
            Rect(left = centerX - bodyHeight / 4f, top = foot - bodyHeight, right = centerX + bodyHeight / 4f, bottom = foot)
        }

    val heightPointer: Offset
        get() = figure.let { Offset(it.center.x - with(density) { RulerPointerGap.toPx() }, it.top) }

    val weightPointerY: Float
        get() = figure.let { it.top + it.height * WeightPointerDrop }
}

@Composable
private fun rememberStagePose(question: AboutYouQuestion, stageSize: Size, height: ScrollPickerState): StagePose {
    val density = LocalDensity.current
    val standing = animatePose(if (question == AboutYouQuestion.SEX) 0f else 1f)
    val zoom = animatePose(if (question == AboutYouQuestion.WEIGHT) WeightZoom else 1f)
    val centerShare = animatePose(
        when (question) {
            AboutYouQuestion.SEX -> 0.5f
            AboutYouQuestion.BIRTH_YEAR -> 0.24f
            AboutYouQuestion.HEIGHT -> 0.25f
            AboutYouQuestion.WEIGHT -> 0.3f
        },
    )
    return remember(stageSize, density, height) { StagePose(stageSize, density, standing, centerShare, zoom, height) }
}

@Composable
private fun animatePose(target: Float): State<Float> =
    animateFloatAsState(target, spring(PoseDamping, PoseStiffness), label = "pose")

@Composable
private fun animateVisibility(target: Float): State<Float> =
    animateFloatAsState(target, spring(dampingRatio = 1f, stiffness = 100f), label = "visibility")

@Composable
private fun QuestionContent(isVisible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val slidePx = with(LocalDensity.current) { EnterSlide.roundToPx() }
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(OnboardingEnterMillis, easing = OnboardingEnterEasing)) +
            slideInHorizontally(tween(OnboardingEnterMillis, easing = OnboardingEnterEasing)) { slidePx },
        exit = fadeOut(tween(ExitMillis)),
        modifier = modifier,
    ) {
        content()
    }
}

@Composable
private fun BirthYearPicker(state: AboutYouUiState, picker: ScrollPickerState, stageHeight: Dp) {
    val wheelHeight = min(YearWheelMaxHeight, stageHeight * YearWheelHeightShare)
    Column(
        Modifier
            .padding(end = YearWheelEnd)
            .offset(y = stageHeight * YearWheelCenterShare - wheelHeight / 2)
            .width(YearWheelWidth),
    ) {
        WheelPicker(
            state = picker,
            itemText = { (state.birthYears.first + it).toString() },
            itemHeight = YearItemHeight,
            textStyle = numeralStyle(YearTextSize, tracking = -1f),
            label = stringResource(R.string.about_you_birth_year_label),
            valueText = state.birthYear.toString(),
            modifier = Modifier
                .fillMaxWidth()
                .height(wheelHeight),
        )
        Text(
            text = stringResource(R.string.about_you_age, state.age),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = -AgeOverlap),
        )
    }
}

@Composable
private fun BoxScope.HeightPicker(state: AboutYouUiState, picker: ScrollPickerState, pose: StagePose) {
    val isActive = state.question == AboutYouQuestion.HEIGHT
    val reveal = rememberReveal(isActive) ?: return
    StraightRuler(
        state = picker,
        tickLabel = { (HeightRangeCm.first + it).toString() },
        pointer = { pose.heightPointer },
        reveal = { reveal.value },
        modifier = Modifier
            .fillMaxSize()
            .pickerWhen(
                isActive = isActive,
                picker = picker,
                stepHeight = StraightRulerStep,
                label = stringResource(R.string.about_you_height_label),
                valueText = stringResource(R.string.about_you_height_spoken, state.heightCm.toString()),
            ),
    )
    Readout(
        value = state.heightCm.toString(),
        unit = stringResource(R.string.about_you_height_unit),
        style = numeralStyle(HeightReadoutSize, tracking = -2f),
        end = HeightReadoutEnd,
        top = { pose.heightPointer.y - HeightReadoutRise.toPx() },
        alpha = { reveal.value },
    )
}

@Composable
private fun BoxScope.WeightPicker(state: AboutYouUiState, picker: ScrollPickerState, pose: StagePose, stageWidth: Dp) {
    val isActive = state.question == AboutYouQuestion.WEIGHT
    val reveal = rememberReveal(isActive) ?: return
    val weightText = rememberWeightFormat().format(state.weightKg)
    CurvedRuler(
        state = picker,
        tickLabel = { (WeightRangeKg.first + it / WeightStepsPerKg).toString() },
        pointerY = { pose.weightPointerY },
        reveal = { reveal.value },
        modifier = Modifier
            .fillMaxSize()
            .pickerWhen(
                isActive = isActive,
                picker = picker,
                stepHeight = CurvedRulerStep,
                label = stringResource(R.string.about_you_weight_label),
                valueText = stringResource(R.string.about_you_weight_spoken, weightText),
            ),
    )
    Readout(
        value = weightText,
        unit = stringResource(R.string.about_you_weight_unit),
        style = numeralStyle(min(WeightReadoutMaxSize, stageWidth * WeightReadoutWidthShare), tracking = -2f),
        end = WeightReadoutEnd,
        top = { pose.weightPointerY - WeightReadoutRise.toPx() },
        alpha = { reveal.value },
    )
}

@Composable
private fun rememberReveal(isActive: Boolean): State<Float>? {
    val reveal = animateFloatAsState(if (isActive) 1f else 0f, spring(dampingRatio = 1f, stiffness = 120f), label = "reveal")
    val isShown by remember { derivedStateOf { reveal.value > 0.01f } }
    return reveal.takeIf { isActive || isShown }
}

@Composable
private fun Modifier.pickerWhen(
    isActive: Boolean,
    picker: ScrollPickerState,
    stepHeight: Dp,
    label: String,
    valueText: String,
): Modifier = if (isActive) {
    scrollPicker(picker, stepHeight, downIncreases = true, label = label, valueText = valueText)
} else {
    this
}

@Composable
private fun BoxScope.Readout(
    value: String,
    unit: String,
    style: TextStyle,
    end: Dp,
    top: Density.() -> Float,
    alpha: () -> Float,
) {
    Row(
        Modifier
            .align(Alignment.TopEnd)
            .padding(end = end)
            .graphicsLayer {
                translationY = top()
                this.alpha = alpha().coerceIn(0f, 1f)
            }
            .clearAndSetSemantics {},
    ) {
        Text(
            text = value,
            style = style,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.alignByBaseline(),
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .alignByBaseline()
                .padding(start = ReadoutUnitGap),
        )
    }
}

@Composable
private fun numeralStyle(size: Dp, tracking: Float): TextStyle = with(LocalDensity.current) {
    MaterialTheme.typography.displayLarge.copy(
        fontSize = size.toSp(),
        lineHeight = size.toSp(),
        letterSpacing = tracking.sp,
        fontFeatureSettings = "tnum",
    )
}

@Composable
private fun rememberWeightFormat(): NumberFormat {
    val languageTag = stringResource(R.string.app_locale)
    return remember(languageTag) {
        NumberFormat.getNumberInstance(Locale.forLanguageTag(languageTag)).apply {
            minimumFractionDigits = 1
            maximumFractionDigits = 1
        }
    }
}

@Composable
private fun DragHint(isVisible: Boolean, figure: BodyFigureState, pose: StagePose) {
    val visibility = animateVisibility(if (isVisible) 1f else 0f)
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.fillMaxSize()) {
        if (visibility.value < 0.01f) return@Canvas
        val wave = if (figure.isStill) 0f else sin(figure.elapsedMillis / HintMillis)
        val body = pose.figure
        val offset = body.height * HintOffsetShare + 3.dp.toPx() * wave
        val y = body.bottom - body.height * HintHeightShare
        val alpha = (visibility.value * (0.35f + 0.25f * wave) + 0.15f).coerceIn(0f, 1f) * visibility.value
        drawChevron(Offset(body.center.x - offset, y), direction = -1f, color = color.copy(alpha = alpha))
        drawChevron(Offset(body.center.x + offset, y), direction = 1f, color = color.copy(alpha = alpha))
    }
}

private fun DrawScope.drawChevron(center: Offset, direction: Float, color: Color) {
    val reachX = HintHalfWidth.toPx() * direction
    val reachY = HintHalfHeight.toPx()
    val path = Path().apply {
        moveTo(center.x - reachX, center.y - reachY)
        lineTo(center.x + reachX, center.y)
        lineTo(center.x - reachX, center.y + reachY)
    }
    drawPath(path, color, style = Stroke(HintStrokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}
