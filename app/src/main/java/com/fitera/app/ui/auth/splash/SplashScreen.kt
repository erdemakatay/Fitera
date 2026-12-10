package com.fitera.app.ui.auth.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitera.app.R
import com.fitera.app.ui.components.FiteraLogo
import com.fitera.app.ui.theme.fitera
import com.fitera.app.ui.theme.fiteraType

@Composable
fun SplashRoute(
    onNavigateToIntro: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnNavigateToIntro by rememberUpdatedState(onNavigateToIntro)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SplashEffect.NavigateToIntro -> currentOnNavigateToIntro()
            }
        }
    }

    SplashScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@Composable
fun SplashScreen(
    state: SplashUiState,
    onIntent: (SplashIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tapLabel = stringResource(R.string.splash_tap_to_continue)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(
                interactionSource = null,
                indication = null,
                onClickLabel = tapLabel,
                role = Role.Button,
            ) { onIntent(SplashIntent.ScreenTapped) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = ScreenHorizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(0.9f))
            LogoRings()
            Spacer(Modifier.weight(0.7f))
            Headline()
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.splash_description),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 0.1.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = DescriptionAlpha),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = DescriptionMaxWidth),
            )
            Spacer(Modifier.weight(1f))
            PageIndicator(pageCount = state.pageCount, currentPage = state.currentPage)
            Spacer(Modifier.height(20.dp))
            Text(
                text = tapLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.fitera.textTertiary,
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun LogoRings() {
    val ringColor = MaterialTheme.colorScheme.outlineVariant
    val arcColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier.size(OuterRingDiameter),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ringStroke = RingStrokeWidth.toPx()
            val arcStroke = ArcStrokeWidth.toPx()
            val outerRadius = (size.minDimension - arcStroke) / 2f
            val innerRadius = InnerRingDiameter.toPx() / 2f
            drawCircle(color = ringColor, radius = outerRadius, style = Stroke(ringStroke))
            drawCircle(color = ringColor, radius = innerRadius, style = Stroke(ringStroke))
            val inset = arcStroke / 2f
            drawArc(
                color = arcColor,
                startAngle = ArcStartAngle,
                sweepAngle = ArcSweepAngle,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - arcStroke, size.height - arcStroke),
                style = Stroke(width = arcStroke),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FiteraLogo(contentDescription = stringResource(R.string.splash_logo))
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.2.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = TaglineAlpha),
            )
        }
    }
}

@Composable
private fun Headline() {
    val main = stringResource(R.string.splash_headline)
    val accent = stringResource(R.string.splash_headline_accent)
    val accentColor = MaterialTheme.colorScheme.primary
    Text(
        text = buildAnnotatedString {
            append(main)
            append('\n')
            withStyle(SpanStyle(color = accentColor)) { append(accent) }
        },
        style = MaterialTheme.fiteraType.brandHeadline,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(IndicatorGap)) {
        repeat(pageCount) { index ->
            Box(
                modifier = Modifier
                    .width(IndicatorWidth)
                    .height(IndicatorHeight)
                    .background(
                        if (index == currentPage) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                    ),
            )
        }
    }
}

private val ScreenHorizontalPadding = 32.dp
private val OuterRingDiameter = 284.dp
private val InnerRingDiameter = 208.dp
private val RingStrokeWidth = 1.dp
private val ArcStrokeWidth = 2.dp
private const val ArcStartAngle = -90f // saat 12 yönü
private const val ArcSweepAngle = 95f
private val IndicatorWidth = 24.dp
private val IndicatorHeight = 2.dp
private val IndicatorGap = 4.dp

private const val TaglineAlpha = 0.88f
private const val DescriptionAlpha = 0.68f
private val DescriptionMaxWidth = 320.dp
