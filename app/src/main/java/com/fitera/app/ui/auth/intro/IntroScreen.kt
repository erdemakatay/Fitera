package com.fitera.app.ui.auth.intro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.ui.components.ChestMuscleThumbnail
import com.fitera.app.ui.components.ChestRegion
import com.fitera.app.ui.components.CoachAvatar
import com.fitera.app.ui.components.CoachRobot
import com.fitera.app.ui.components.FiteraLogo
import com.fitera.app.ui.components.FormGuideFigure
import com.fitera.app.ui.components.FormGuideFigureMaxHeight
import com.fitera.app.ui.components.MealScanFigure
import com.fitera.app.ui.components.MealScanFigureMaxHeight
import com.fitera.app.ui.theme.fiteraType

private val TopBarLogoWidth = 44.dp
private val TextHorizontalPadding = 32.dp
private val ButtonHorizontalPadding = 38.dp
private val ButtonHeight = 50.dp

private val RingStrokeWidth = 1.dp
private val DiscRadius = 75.dp
private const val DiscFillAlpha = 0.06f
private const val DiscEdgeAlpha = 0.22f
private val Rings = listOf(120.dp to 0.10f, 167.dp to 0.06f, 217.dp to 0.05f)
private val RobotOffsetY = (-11).dp

private val UserBubbleMaxWidth = 246.dp
private val UserBubbleEndPadding = 8.dp
private val UserBubbleShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 4.dp, bottomStart = 12.dp)
private val CoachBubbleMaxWidth = 218.dp
private val CoachAvatarStartPadding = 36.dp
private val CoachBubbleShape = RoundedCornerShape(12.dp)

private val IndicatorSize = 4.dp
private val IndicatorActiveWidth = 20.dp
private val IndicatorGap = 6.dp
private const val IndicatorInactiveAlpha = 0.25f

private const val DescriptionAlpha = 0.68f
private val DescriptionMaxWidth = 300.dp

private val FigureToMusclesGap = 12.dp

private val MacroPillHeight = 42.dp
private val MacroPillHorizontalPadding = 19.dp
private val MacroDividerHeight = 18.dp
private const val MacroTextAlpha = 0.75f
// Görseldeki satır kırılmaları için ("…eder, / …edip / onaylarsın.")
private val MealDescriptionMaxWidth = 280.dp


@Composable
fun IntroRoute(
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IntroViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateToRegister by rememberUpdatedState(onNavigateToRegister)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is IntroEffect.NavigateToRegister -> currentOnNavigateToRegister()
            }
        }
    }

    IntroScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun IntroScreen(
    state: IntroUiState,
    onIntent: (IntroIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TopBar(onSkip = { onIntent(IntroIntent.SkipClicked) })
        Spacer(Modifier.height(24.dp))
        StepPager(
            state = state,
            onIntent = onIntent,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.height(24.dp))
        PageIndicator(pageCount = state.pageCount, currentPage = state.currentPage)
        Spacer(Modifier.height(21.dp))
        Button(
            onClick = { onIntent(IntroIntent.PrimaryClicked) },
            modifier = Modifier
                .padding(horizontal = ButtonHorizontalPadding)
                .fillMaxWidth()
                .height(ButtonHeight),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
        ) {
            Text(
                text = stringResource(R.string.intro_start),
                style = MaterialTheme.fiteraType.brandButton,
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun TopBar(onSkip: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, start = 24.dp, end = 24.dp)
            .height(48.dp),
    ) {
        FiteraLogo(
            contentDescription = stringResource(R.string.app_name),
            width = TopBarLogoWidth,
            modifier = Modifier.align(Alignment.Center),
        )
        TextButton(
            onClick = onSkip,
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            Text(
                text = stringResource(R.string.intro_skip),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Adımlar kaydırılarak ya da birincil butonla değişir. Doğruluk kaynağı `state.currentPage`'dir:
 * kaydırma oturunca `PageChanged` gönderilir, butonla gelen adım değişikliğine pager kayarak uyar.
 */
@Composable
private fun StepPager(
    state: IntroUiState,
    onIntent: (IntroIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(initialPage = state.currentPage) { state.pageCount }
    val currentOnIntent by rememberUpdatedState(onIntent)

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            currentOnIntent(IntroIntent.PageChanged(page))
        }
    }
    LaunchedEffect(state.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) { page ->
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (page) {
                1 -> FormStep()
                2 -> MealStep()
                else -> CoachStep()
            }
        }
    }
}

/** 1. adım: AI koç. */
@Composable
private fun ColumnScope.CoachStep() {
    CoachHero(modifier = Modifier.weight(1f))
    StepText(
        headline = stringResource(R.string.intro_coach_headline),
        description = stringResource(R.string.intro_coach_description),
    )
}

/** 2. adım: form rehberi ve kas haritası. Figür, alan daralırsa oranını koruyarak küçülür. */
@Composable
private fun ColumnScope.FormStep() {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        FormGuideFigure(
            backStraightLabel = stringResource(R.string.intro_form_back_straight),
            modifier = Modifier
                .weight(1f, fill = false)
                .heightIn(max = FormGuideFigureMaxHeight),
        )
        Spacer(Modifier.height(FigureToMusclesGap))
        Row {
            ChestMuscleThumbnail(ChestRegion.MID_LOWER, stringResource(R.string.intro_form_muscle_mid_lower_chest))
            ChestMuscleThumbnail(ChestRegion.UPPER, stringResource(R.string.intro_form_muscle_upper_chest))
            ChestMuscleThumbnail(ChestRegion.INNER, stringResource(R.string.intro_form_muscle_inner_chest))
        }
    }
    StepText(
        headline = stringResource(R.string.intro_form_headline),
        description = stringResource(R.string.intro_form_description),
    )
}

/** 3. adım: yemek tanıma. Makro hapı halkanın alt kenarına yaslanır; figür alan daralırsa küçülür. */
@Composable
private fun ColumnScope.MealStep() {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        MealScanFigure(
            salmonLabel = stringResource(R.string.intro_meal_salmon),
            bulgurLabel = stringResource(R.string.intro_meal_bulgur),
            rocketLabel = stringResource(R.string.intro_meal_rocket),
            modifier = Modifier
                .weight(1f, fill = false)
                .heightIn(max = MealScanFigureMaxHeight),
        )
        MacroPill()
    }
    StepText(
        headline = stringResource(R.string.intro_meal_headline),
        description = stringResource(R.string.intro_meal_description),
        descriptionMaxWidth = MealDescriptionMaxWidth,
    )
}

@Composable
private fun MacroPill() {
    Row(
        modifier = Modifier
            .height(MacroPillHeight)
            .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape)
            .padding(horizontal = MacroPillHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.intro_meal_kcal_value),
            // Görselde rakamlar ≈ 15 dp yüksekliğinde, italik ve vurgu renginde
            style = MaterialTheme.fiteraType.brandHeadline.copy(fontSize = 21.sp, lineHeight = 24.sp),
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = stringResource(R.string.intro_meal_kcal_unit),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(width = 1.dp, height = MacroDividerHeight)
                .background(MaterialTheme.colorScheme.outline),
        )
        Spacer(Modifier.width(13.dp))
        Text(
            text = stringResource(R.string.intro_meal_macros),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = MacroTextAlpha),
        )
    }
}

/** Adımın başlığı ve açıklaması; hero ile arası 1. adımla aynı. */
@Composable
private fun StepText(headline: String, description: String, descriptionMaxWidth: Dp = DescriptionMaxWidth) {
    Spacer(Modifier.height(18.dp))
    Text(
        text = headline,
        style = MaterialTheme.fiteraType.brandHeadline,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = TextHorizontalPadding),
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = DescriptionAlpha),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(horizontal = TextHorizontalPadding)
            .widthIn(max = descriptionMaxWidth),
    )
}

/**
 * Halkalar, koç ve iki sohbet balonu. Halkaların merkezi alanın merkezidir; kullanıcı balonu
 * üst kenara, koç balonu alt kenara yaslanır (görselde ikisi merkeze eşit uzaklıkta).
 */
@Composable
private fun CoachHero(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val stroke = Stroke(width = RingStrokeWidth.toPx())
                drawCircle(accent.copy(alpha = DiscFillAlpha), radius = DiscRadius.toPx())
                drawCircle(accent.copy(alpha = DiscEdgeAlpha), radius = DiscRadius.toPx(), style = stroke)
                Rings.forEach { (radius, alpha) ->
                    drawCircle(accent.copy(alpha = alpha), radius = radius.toPx(), style = stroke)
                }
            },
    ) {
        CoachRobot(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = RobotOffsetY),
        )
        UserBubble(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = UserBubbleEndPadding),
        )
        CoachBubble(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = CoachAvatarStartPadding),
        )
    }
}

@Composable
private fun UserBubble(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.intro_coach_user_message),
        style = bubbleTextStyle(),
        color = MaterialTheme.colorScheme.inverseOnSurface,
        modifier = modifier
            .widthIn(max = UserBubbleMaxWidth)
            .background(MaterialTheme.colorScheme.inverseSurface, UserBubbleShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    )
}

@Composable
private fun CoachBubble(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CoachAvatar(modifier = Modifier.padding(top = 4.dp))
        Text(
            text = stringResource(R.string.intro_coach_reply),
            style = bubbleTextStyle(),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .widthIn(max = CoachBubbleMaxWidth)
                .background(MaterialTheme.colorScheme.surfaceContainer, CoachBubbleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CoachBubbleShape)
                .padding(12.dp),
        )
    }
}

@Composable
private fun bubbleTextStyle() = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp)

/** Etkin adım hap, diğerleri nokta. */
@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(IndicatorGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val active = index == currentPage
            Box(
                modifier = Modifier
                    .size(height = IndicatorSize, width = if (active) IndicatorActiveWidth else IndicatorSize)
                    .background(
                        color = if (active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = IndicatorInactiveAlpha)
                        },
                        shape = CircleShape,
                    ),
            )
        }
    }
}

