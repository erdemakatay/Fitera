package com.fitera.app.ui.onboarding.schedule

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.ui.components.OnboardingHorizontalPadding
import com.fitera.app.ui.components.OnboardingScaffold
import com.fitera.app.ui.components.WheelPicker
import com.fitera.app.ui.components.isCompactHeight
import com.fitera.app.ui.components.mix
import com.fitera.app.ui.components.rememberScrollPickerState
import kotlin.math.min
import kotlin.math.sqrt

private const val DaysInWeek = 7

private val TrainingDaySpread = mapOf(
    1 to setOf(3),
    2 to setOf(1, 4),
    3 to setOf(0, 2, 4),
    4 to setOf(0, 1, 3, 4),
    5 to setOf(0, 1, 2, 4, 5),
    6 to setOf(0, 1, 2, 3, 4, 5),
    7 to setOf(0, 1, 2, 3, 4, 5, 6),
)

private const val MinutesPerRow = 5
private const val ChartRows = 24
private const val DotsPerRow = 3
private val ChartMaxHeight = 250.dp
private val UnlitDotRadius = 1.15.dp
private const val LitDotShare = 0.43f
private const val UnlitDotEmphasis = 0.35f

private val ContentMinHeight = 440.dp
private val ContentMinHeightCompact = 345.dp
private val BoxGap = 9.dp
private val BoxShape = RoundedCornerShape(24.dp)

private val BoxTitlePadding = 6.dp
private val WheelHeight = 168.dp
private val WheelHeightCompact = 132.dp
private val WheelItemHeight = 54.dp
private val WheelTextSize = 46.dp
private val WheelEdgeFade = 0.05f..0.36f

@Composable
fun ScheduleRoute(
    onNavigateBack: () -> Unit,
    onNavigateToLimitations: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScheduleViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToLimitations by rememberUpdatedState(onNavigateToLimitations)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ScheduleEffect.NavigateToLimitations -> currentOnNavigateToLimitations()
                is ScheduleEffect.NavigateBack -> currentOnNavigateBack()
            }
        }
    }

    ScheduleScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun ScheduleScreen(
    state: ScheduleUiState,
    onIntent: (ScheduleIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    OnboardingScaffold(
        step = 3,
        title = stringResource(R.string.schedule_title),
        description = stringResource(R.string.schedule_description),
        buttonText = stringResource(R.string.onboarding_continue),
        isButtonEnabled = true,
        onButtonClick = { onIntent(ScheduleIntent.ContinueClicked) },
        onBack = { onIntent(ScheduleIntent.BackClicked) },
        modifier = modifier,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val minHeight = if (isCompactHeight()) ContentMinHeightCompact else ContentMinHeight
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .height(max(maxHeight, minHeight))
                    .padding(horizontal = OnboardingHorizontalPadding)
                    .padding(bottom = 14.dp),
            ) {
                WeekChart(
                    daysPerWeek = state.daysPerWeek,
                    minutesPerSession = state.minutesPerSession,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = ChartMaxHeight)
                        .fillMaxSize(),
                )
                WeeklyTotal(state.weeklyMinutes)
                Row(horizontalArrangement = Arrangement.spacedBy(BoxGap)) {
                    WheelBox(
                        title = stringResource(R.string.schedule_days_label),
                        unit = stringResource(R.string.schedule_days_unit),
                        options = DaysPerWeekOptions,
                        selected = state.daysPerWeek,
                        onSelect = { onIntent(ScheduleIntent.DaysChanged(it)) },
                        label = stringResource(R.string.schedule_days_name),
                        valueText = stringResource(R.string.schedule_days_spoken, state.daysPerWeek),
                    )
                    WheelBox(
                        title = stringResource(R.string.schedule_minutes_label),
                        unit = stringResource(R.string.schedule_minutes_unit),
                        options = MinutesPerSessionOptions,
                        selected = state.minutesPerSession,
                        onSelect = { onIntent(ScheduleIntent.MinutesChanged(it)) },
                        label = stringResource(R.string.schedule_minutes_name),
                        valueText = stringResource(R.string.schedule_minutes_spoken, state.minutesPerSession),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekChart(daysPerWeek: Int, minutesPerSession: Int, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val trainingDays = TrainingDaySpread.getValue(daysPerWeek)
    val filledRows = List(DaysInWeek) { day ->
        val stiffness = 130f - 9f * day
        animateFloatAsState(
            targetValue = if (day in trainingDays) minutesPerSession / MinutesPerRow.toFloat() else 0f,
            animationSpec = spring(dampingRatio = 17f / (2f * sqrt(stiffness)), stiffness = stiffness),
            label = "day $day",
        )
    }
    val unlitColor = lerp(colors.outline, colors.onSurfaceVariant, UnlitDotEmphasis)
    Canvas(modifier) {
        val pitch = min(size.width / DaysInWeek / (DotsPerRow + 0.9f), (size.height - 4.dp.toPx()) / (ChartRows + 0.6f))
        val dayWidth = (size.width - pitch * DotsPerRow) / (DaysInWeek - 1)
        filledRows.forEachIndexed { day, filled ->
            for (row in 0 until ChartRows) {
                val lit = (filled.value - row).coerceIn(0f, 1f)
                val radius = mix(UnlitDotRadius.toPx(), pitch * LitDotShare, lit)
                val color = lerp(unlitColor, colors.primary, lit)
                val y = size.height - pitch * (row + 0.6f) - 2.dp.toPx()
                for (dot in 0 until DotsPerRow) {
                    drawCircle(color, radius, Offset(day * dayWidth + pitch * (dot + 0.5f), y))
                }
            }
        }
    }
}

@Composable
private fun WeeklyTotal(minutes: Int) {
    val isCompact = isCompactHeight()
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (isCompact) 6.dp else 12.dp, bottom = if (isCompact) 10.dp else 18.dp),
    ) {
        Text(
            text = stringResource(R.string.schedule_total_label),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alignByBaseline(),
        )
        Text(
            text = durationText(minutes),
            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.alignByBaseline(),
        )
    }
}

@Composable
private fun durationText(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> stringResource(R.string.schedule_total_minutes, rest)
        rest == 0 -> stringResource(R.string.schedule_total_hours, hours)
        else -> stringResource(R.string.schedule_total_hours_minutes, hours, rest)
    }
}

@Composable
private fun RowScope.WheelBox(
    title: String,
    unit: String,
    options: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit,
    label: String,
    valueText: String,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val textSize = with(LocalDensity.current) { WheelTextSize.toSp() }
    val isCompact = isCompactHeight()
    val picker = rememberScrollPickerState(
        index = options.indexOf(selected),
        lastIndex = options.lastIndex,
        onIndexChange = { onSelect(options[it]) },
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .background(colors.surfaceContainer, BoxShape)
            .padding(top = if (isCompact) 12.dp else 18.dp, bottom = if (isCompact) 10.dp else 16.dp),
    ) {
        Text(
            text = title,
            style = typography.labelMedium.copy(fontSize = 11.5.sp, letterSpacing = 1.1.sp),
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(horizontal = BoxTitlePadding),
        )
        WheelPicker(
            state = picker,
            itemText = { options[it].toString() },
            itemHeight = WheelItemHeight,
            textStyle = typography.displaySmall.copy(
                fontSize = textSize,
                lineHeight = textSize,
                letterSpacing = (-1).sp,
                fontFeatureSettings = "tnum",
            ),
            label = label,
            valueText = valueText,
            edgeFade = WheelEdgeFade,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isCompact) WheelHeightCompact else WheelHeight),
        )
        Text(text = unit, style = typography.bodyMedium, color = colors.onSurfaceVariant)
    }
}
