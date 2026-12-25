package com.fitera.app.ui.home.home

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.fitera.app.R
import com.fitera.app.data.model.BodyArea
import com.fitera.app.data.model.FitnessGoal
import com.fitera.app.data.model.FitnessLevel
import com.fitera.app.data.model.TodaySummary
import com.fitera.app.data.model.TodayWorkout
import com.fitera.app.ui.components.AppleIcon
import com.fitera.app.ui.components.DotChartShape
import com.fitera.app.ui.components.FittedText
import com.fitera.app.ui.components.FlameIcon
import com.fitera.app.ui.components.ModuleCard
import com.fitera.app.ui.components.MoonIcon
import com.fitera.app.ui.components.PersonIcon
import com.fitera.app.ui.components.PlayIcon
import com.fitera.app.ui.components.PlusIcon
import com.fitera.app.ui.components.SharedPart
import com.fitera.app.ui.components.SparkIcon
import com.fitera.app.ui.components.WaterCard
import com.fitera.app.ui.components.finalSizeInTransition
import com.fitera.app.ui.components.moduleValue
import com.fitera.app.ui.components.rememberNumberFormat
import com.fitera.app.ui.components.screenEntrance
import com.fitera.app.ui.components.sharedPart
import com.fitera.app.ui.components.withFullLines
import com.fitera.app.ui.main.mainBarSpace
import com.fitera.app.ui.theme.fitera
import com.fitera.app.util.asPersonName
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val ClockTickMillis = 15 * 60_000L
private const val MinutesPerHour = 60

private val CardSidePadding = 16.dp
private val TextSidePadding = 20.dp
private val TopGap = 8.dp
private val HeaderCardGap = 14.dp
private val CardGap = 10.dp
private val BottomGap = 16.dp
private const val StatusFadeStart = 0.6f
private val CardShape = RoundedCornerShape(28.dp)
private val AvatarSize = 48.dp

private val BadgeHeight = 26.dp
private val BadgeShape = RoundedCornerShape(13.dp)
private val BadgeIconSize = 16.dp
private val StartButtonSize = 62.dp
private val StartIconSize = 22.dp
private val CreateButtonHeight = 50.dp
private val CreateIconSize = 20.dp
private const val PressedScale = 0.95f

private val CoachBadgeSize = 38.dp
private val CoachIconSize = 18.dp
private const val NoteBorderAlpha = 0.14f
private const val NoteTextAlpha = 0.9f

private val EntranceEasing = CubicBezierEasing(0.22f, 0.9f, 0.2f, 1f)
private val WorkoutTextEntrance = fadeIn(tween(360, delayMillis = 120, easing = EntranceEasing))
private val CoachNoteEntrance = fadeIn(tween(240, delayMillis = 470)) +
    slideInVertically(tween(560, delayMillis = 470, easing = EntranceEasing)) { height -> -height / 3 }

private const val ModulesShare = 0.592f
private val ModuleIconSize = 17.dp

@Composable
fun HomeRoute(
    onNavigateToProfile: () -> Unit,
    onNavigateToWorkout: () -> Unit,
    onNavigateToProgramCreation: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateToProfile by rememberUpdatedState(onNavigateToProfile)
    val currentOnNavigateToWorkout by rememberUpdatedState(onNavigateToWorkout)
    val currentOnNavigateToProgramCreation by rememberUpdatedState(onNavigateToProgramCreation)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.NavigateToProfile -> currentOnNavigateToProfile()
                is HomeEffect.NavigateToWorkout -> currentOnNavigateToWorkout()
                is HomeEffect.NavigateToProgramCreation -> currentOnNavigateToProgramCreation()
            }
        }
    }
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                val now = System.currentTimeMillis()
                viewModel.onIntent(HomeIntent.TimeChanged(now))
                delay(ClockTickMillis - now % ClockTickMillis)
            }
        }
    }

    HomeScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        FillingColumn(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(top = TopGap, bottom = mainBarSpace() + BottomGap),
        ) {
            HomeHeader(state, onProfileClick = { onIntent(HomeIntent.ProfileClicked) })
            Spacer(Modifier.height(HeaderCardGap))
            WorkoutCard(state, onIntent)
            Spacer(Modifier.height(CardGap))
            CoachNoteCard(coachNote(state))
            TodayHeader(state.goalsPercent)
            TodayModules(state.today, onIntent)
        }
        StatusBarFade()
    }
}

@Composable
private fun FillingColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val childConstraints = Constraints(maxWidth = constraints.maxWidth)
        val sections = measurables.dropLast(1).map { it.measure(childConstraints) }
        val usedHeight = sections.sumOf { it.height }
        val freeHeight = (constraints.minHeight - usedHeight).coerceAtLeast(0)
        val lastSection = measurables.last().measure(childConstraints.copy(minHeight = freeHeight))
        layout(constraints.maxWidth, usedHeight + lastSection.height) {
            var y = 0
            (sections + lastSection).forEach { section ->
                section.placeRelative(0, y)
                y += section.height
            }
        }
    }
}

@Composable
private fun StatusBarFade() {
    val background = MaterialTheme.colorScheme.background
    Box(
        Modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(Brush.verticalGradient(StatusFadeStart to background, 1f to background.copy(alpha = 0f))),
    )
}

@Composable
private fun HomeHeader(state: HomeUiState, onProfileClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Row(
        modifier = Modifier.padding(start = TextSidePadding, end = CardSidePadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = dateText(state.nowMillis),
                style = typography.labelSmall.withFullLines,
                color = colors.onSurfaceVariant,
            )
            FittedText(
                text = greeting(state.dayPart, state.name),
                style = typography.headlineMedium.copy(
                    color = colors.onSurface,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.061).em,
                ),
                modifier = Modifier.semantics { heading() },
            )
        }
        Avatar(state.name, onProfileClick)
    }
}

@Composable
private fun Avatar(name: String?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(R.string.main_tab_profile)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(AvatarSize)
            .clip(CircleShape)
            .border(1.dp, colors.outline, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        if (name.isNullOrBlank()) {
            PersonIcon(color = colors.onSurface)
        } else {
            Text(
                text = name.take(1).uppercase(appLocale()),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
            )
        }
    }
}

@Composable
private fun WorkoutCard(state: HomeUiState, onIntent: (HomeIntent) -> Unit) {
    val workout = state.today.workout
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(horizontal = CardSidePadding)
            .fillMaxWidth()
            .sharedPart(SharedPart.WORKOUT_CARD)
            .background(MaterialTheme.colorScheme.surfaceContainer, CardShape),
    ) {
        if (workout != null) {
            TodayWorkoutContent(
                workout = workout,
                streakDays = state.today.streakDays,
                onStart = { onIntent(HomeIntent.StartWorkoutClicked) },
            )
        } else {
            FirstProgramContent(
                title = firstProgramTitle(state),
                detail = firstProgramDetail(state),
                onCreate = { onIntent(HomeIntent.CreateProgramClicked) },
            )
        }
    }
}

@Composable
private fun TodayWorkoutContent(workout: TodayWorkout, streakDays: Int?, onStart: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val startDescription = stringResource(R.string.home_workout_start)
    Column(Modifier.padding(start = 24.dp, end = 22.dp, top = 20.dp, bottom = 18.dp)) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .screenEntrance(WorkoutTextEntrance),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.home_workout_label),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier
                    .heightIn(min = BadgeHeight)
                    .wrapContentHeight(),
            )
            streakDays?.let { days -> StreakBadge(days) }
        }
        Spacer(Modifier.height(18.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WorkoutTitle(
                title = workout.name,
                detail = stringResource(
                    R.string.home_workout_detail,
                    workout.focus,
                    workout.minutes,
                    workout.moveCount,
                ),
                modifier = Modifier.weight(1f),
            )
            WorkoutButton(
                onClick = onStart,
                modifier = Modifier
                    .size(StartButtonSize)
                    .semantics { contentDescription = startDescription },
            ) {
                PlayIcon(color = colors.inverseOnSurface, size = StartIconSize)
            }
        }
    }
}

@Composable
private fun FirstProgramContent(title: String, detail: String?, onCreate: () -> Unit) {
    val contentColor = MaterialTheme.colorScheme.inverseOnSurface
    Column(
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WorkoutTitle(title, detail, isCentered = true)
        WorkoutButton(onClick = onCreate, modifier = Modifier.heightIn(min = CreateButtonHeight)) {
            Row(
                modifier = Modifier.padding(start = 20.dp, end = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlusIcon(color = contentColor, size = CreateIconSize)
                FittedText(
                    text = AnnotatedString(stringResource(R.string.home_first_program_create)),
                    style = MaterialTheme.typography.labelLarge.copy(color = contentColor),
                )
            }
        }
    }
}

@Composable
private fun WorkoutTitle(title: String, detail: String?, modifier: Modifier = Modifier, isCentered: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = modifier
            .screenEntrance(WorkoutTextEntrance)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        FittedText(
            text = AnnotatedString(title),
            style = typography.headlineLarge.copy(
                color = colors.onSurface,
                fontSize = 36.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.064).em,
            ),
        )
        if (detail != null) {
            Text(
                text = detail,
                style = typography.bodyMedium.withFullLines,
                color = colors.onSurfaceVariant,
                textAlign = if (isCentered) TextAlign.Center else TextAlign.Start,
            )
        }
    }
}

@Composable
private fun WorkoutButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interactions = remember { MutableInteractionSource() }
    val isPressed by interactions.collectIsPressedAsState()
    val scale = animateFloatAsState(if (isPressed) PressedScale else 1f, label = "press")
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sharedPart(SharedPart.WORKOUT_BUTTON)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clip(CircleShape)
            .background(colors.inverseSurface)
            .clickable(interactions, ripple(color = colors.inverseOnSurface), role = Role.Button, onClick = onClick),
    ) {
        Box(
            Modifier
                .screenEntrance(WorkoutTextEntrance)
                .finalSizeInTransition(),
        ) {
            content()
        }
    }
}

@Composable
private fun StreakBadge(days: Int) {
    val color = MaterialTheme.fitera.activeCoral
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .heightIn(min = BadgeHeight)
            .background(MaterialTheme.fitera.streakContainer, BadgeShape)
            .padding(start = 7.dp, end = 11.dp),
    ) {
        FlameIcon(color, size = BadgeIconSize)
        Text(
            text = stringResource(R.string.home_streak, days),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
            color = color,
        )
    }
}

@Composable
private fun CoachNoteCard(note: String) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val background = Brush.linearGradient(listOf(MaterialTheme.fitera.coachNoteStart, colors.primaryContainer))
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .padding(horizontal = CardSidePadding)
            .fillMaxWidth()
            .screenEntrance(CoachNoteEntrance)
            .background(background, CardShape)
            .border(1.dp, colors.primary.copy(alpha = NoteBorderAlpha), CardShape)
            .padding(start = 21.dp, top = 18.dp, end = 20.dp, bottom = 17.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(CoachBadgeSize)
                .background(colors.primary, CircleShape),
        ) {
            SparkIcon(color = colors.onPrimary, size = CoachIconSize)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = stringResource(R.string.home_coach_note_label),
                style = typography.labelSmall.copy(fontWeight = FontWeight.SemiBold).withFullLines,
                color = colors.primary,
            )
            Text(
                text = note,
                style = typography.bodyMedium.withFullLines,
                color = colors.onSurface.copy(alpha = NoteTextAlpha),
            )
        }
    }
}

@Composable
private fun TodayHeader(goalsPercent: Int?) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Row(
        modifier = Modifier
            .padding(start = TextSidePadding, end = TextSidePadding, top = 14.dp, bottom = 10.dp)
            .heightIn(min = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.home_today),
            style = typography.labelSmall.withFullLines,
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        if (goalsPercent != null) {
            Text(
                text = buildAnnotatedString {
                    append(stringResource(R.string.home_goals))
                    append(' ')
                    withStyle(SpanStyle(color = colors.onSurface, fontWeight = FontWeight.SemiBold)) {
                        append(stringResource(R.string.home_goals_percent, goalsPercent))
                    }
                },
                style = typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 14.sp).withFullLines,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TodayModules(today: TodaySummary, onIntent: (HomeIntent) -> Unit) {
    val moduleColors = MaterialTheme.fitera
    val numbers = rememberNumberFormat()
    Layout(
        modifier = Modifier.padding(horizontal = CardSidePadding),
        content = {
            ModuleCard(
                title = stringResource(R.string.home_activity),
                color = moduleColors.activity,
                chart = DotChartShape.STAIRS,
                fraction = today.steps?.fraction,
                value = today.steps?.let {
                    moduleValue(numbers.format(it.value) to stringResource(R.string.home_activity_unit))
                },
                emptyText = stringResource(R.string.home_activity_empty),
                icon = { FlameIcon(moduleColors.activity, size = ModuleIconSize) },
            )
            ModuleCard(
                title = stringResource(R.string.home_nutrition),
                color = moduleColors.nutrition,
                chart = DotChartShape.PLATE,
                fraction = today.calories?.fraction,
                value = today.calories?.let {
                    moduleValue(numbers.format(it.value) to stringResource(R.string.home_nutrition_unit))
                },
                emptyText = stringResource(R.string.home_nutrition_empty),
                icon = { AppleIcon(moduleColors.nutrition, size = ModuleIconSize) },
            )
            ModuleCard(
                title = stringResource(R.string.home_sleep),
                color = moduleColors.sleep,
                chart = DotChartShape.MOON,
                fraction = today.sleepMinutes?.fraction,
                value = today.sleepMinutes?.let {
                    moduleValue(
                        numbers.format(it.value / MinutesPerHour) to stringResource(R.string.home_sleep_hours_unit),
                        numbers.format(it.value % MinutesPerHour) to stringResource(R.string.home_sleep_minutes_unit),
                    )
                },
                emptyText = stringResource(R.string.home_sleep_empty),
                icon = { MoonIcon(moduleColors.sleep, size = ModuleIconSize) },
            )
            WaterCard(
                waterMl = today.waterMl.value,
                goalMl = today.waterMl.goal,
                onAdd = { ml -> onIntent(HomeIntent.WaterAdded(ml)) },
                onRemove = { ml -> onIntent(HomeIntent.WaterRemoved(ml)) },
            )
        },
    ) { measurables, constraints ->
        val gap = CardGap.roundToPx()
        val modulesWidth = ((constraints.maxWidth - gap) * ModulesShare).roundToInt()
        val moduleCount = measurables.size - 1
        val gaps = gap * (moduleCount - 1)
        val moduleHeight = ((constraints.minHeight - gaps) / moduleCount).coerceAtLeast(0)
        val moduleConstraints = Constraints(modulesWidth, modulesWidth, minHeight = moduleHeight)
        val modules = measurables.dropLast(1).map { it.measure(moduleConstraints) }
        val height = modules.sumOf { it.height } + gaps
        val waterWidth = constraints.maxWidth - gap - modulesWidth
        val water = measurables.last().measure(Constraints.fixed(waterWidth, height))
        layout(constraints.maxWidth, height) {
            var y = 0
            modules.forEach { module ->
                module.placeRelative(0, y)
                y += module.height + gap
            }
            water.placeRelative(modulesWidth + gap, 0)
        }
    }
}

@Composable
private fun appLocale(): Locale {
    val languageTag = stringResource(R.string.app_locale)
    return remember(languageTag) { Locale.forLanguageTag(languageTag) }
}

@Composable
private fun dateText(millis: Long): String {
    val locale = appLocale()
    val pattern = stringResource(R.string.home_date_pattern)
    return remember(millis, locale, pattern) {
        SimpleDateFormat(pattern, locale).format(Date(millis)).uppercase(locale)
    }
}

@Composable
private fun greeting(dayPart: DayPart, name: String?): AnnotatedString {
    val greeting = stringResource(dayPart.greeting)
    val locale = appLocale()
    return buildAnnotatedString {
        append(greeting)
        if (!name.isNullOrBlank()) {
            append(", ")
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(name.asPersonName(locale)) }
        }
    }
}

@Composable
private fun firstProgramTitle(state: HomeUiState): String = state.weeklySchedule
    ?.let { stringResource(R.string.home_first_program_days, it.daysPerWeek) }
    ?: stringResource(R.string.home_first_program_title)

@Composable
private fun firstProgramDetail(state: HomeUiState): String? {
    val schedule = state.weeklySchedule ?: return null
    val trainingGoal = state.trainingGoal ?: return null
    return stringResource(
        R.string.home_first_program_detail,
        schedule.minutesPerSession,
        stringResource(trainingGoal.goal.label),
        stringResource(trainingGoal.level.label),
    )
}

@Composable
private fun coachNote(state: HomeUiState): String {
    state.today.coachNote?.let { return it }
    val areas = BodyArea.entries.filter { it in state.limitedAreas }.map { stringResource(it.objectForm) }
    if (areas.isEmpty()) return stringResource(R.string.home_coach_note_plan)
    val list = if (areas.size == 1) {
        areas.single()
    } else {
        val beginning = areas.dropLast(1).reduce { list, area -> stringResource(R.string.home_area_list, list, area) }
        stringResource(R.string.home_area_list_last, beginning, areas.last())
    }
    return stringResource(R.string.home_coach_note_areas, list)
}

private val DayPart.greeting: Int
    get() = when (this) {
        DayPart.MORNING -> R.string.home_greeting_morning
        DayPart.AFTERNOON -> R.string.home_greeting_afternoon
        DayPart.EVENING -> R.string.home_greeting_evening
        DayPart.NIGHT -> R.string.home_greeting_night
    }

private val FitnessGoal.label: Int
    get() = when (this) {
        FitnessGoal.LOSE_WEIGHT -> R.string.goal_lose_weight
        FitnessGoal.GAIN_MUSCLE -> R.string.goal_gain_muscle
        FitnessGoal.CONDITIONING -> R.string.goal_conditioning
        FitnessGoal.STAY_FIT -> R.string.goal_stay_fit
    }

private val FitnessLevel.label: Int
    get() = when (this) {
        FitnessLevel.BEGINNER -> R.string.goal_level_beginner
        FitnessLevel.INTERMEDIATE -> R.string.goal_level_intermediate
        FitnessLevel.ADVANCED -> R.string.goal_level_advanced
    }

private val BodyArea.objectForm: Int
    get() = when (this) {
        BodyArea.SHOULDER -> R.string.home_area_shoulder
        BodyArea.LOWER_BACK -> R.string.home_area_lower_back
        BodyArea.KNEE -> R.string.home_area_knee
        BodyArea.NECK -> R.string.home_area_neck
        BodyArea.ELBOW -> R.string.home_area_elbow
        BodyArea.WRIST -> R.string.home_area_wrist
        BodyArea.HIP -> R.string.home_area_hip
    }
