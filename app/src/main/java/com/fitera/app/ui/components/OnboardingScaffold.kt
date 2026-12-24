package com.fitera.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitera.app.R

val OnboardingHorizontalPadding = 24.dp

private const val StepCount = 5
private val TopBarHeight = 48.dp
private val BackButtonSize = 48.dp
private val ProgressHeight = 2.dp
private val DescriptionMaxWidth = 330.dp
private val ButtonHeight = 56.dp
private const val DisabledContainerAlpha = 0.12f
private const val DisabledContentAlpha = 0.45f
private const val PressedButtonScale = 0.98f
private val CompactHeight = 740.dp

const val OnboardingEnterMillis = 420
val OnboardingEnterEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private const val ProgressMillis = 600
private const val ButtonColorMillis = 300
private const val HeaderExitMillis = 90
private val EnterSlide = 14.dp

@Composable
fun isCompactHeight(): Boolean = LocalWindowInfo.current.containerDpSize.height <= CompactHeight

@Composable
fun OnboardingScaffold(
    step: Int,
    title: String,
    description: String,
    buttonText: String,
    isButtonEnabled: Boolean,
    onButtonClick: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    progress: Float = step / StepCount.toFloat(),
    content: @Composable BoxScope.() -> Unit,
) {
    BackHandler(enabled = onBack != null) { onBack?.invoke() }

    var shownProgress by rememberSaveable { mutableFloatStateOf((step - 1) / StepCount.toFloat()) }
    val slide = remember { Animatable(if (shownProgress == progress) -1f else 1f) }
    LaunchedEffect(progress) { shownProgress = progress }
    LaunchedEffect(Unit) { slide.animateTo(0f, tween(OnboardingEnterMillis, easing = OnboardingEnterEasing)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        OnboardingTopBar(step = step, progress = shownProgress, onBack = onBack)
        OnboardingHeader(
            title = title,
            description = description,
            progress = progress,
            modifier = Modifier.graphicsLayer { translationX = slide.value * EnterSlide.toPx() },
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .graphicsLayer { translationX = slide.value * EnterSlide.toPx() },
            content = content,
        )
        OnboardingButton(text = buttonText, isEnabled = isButtonEnabled, onClick = onButtonClick)
    }
}

@Composable
fun OnboardingSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
private fun OnboardingTopBar(step: Int, progress: Float, onBack: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    val filled = animateFloatAsState(progress, tween(ProgressMillis, easing = OnboardingEnterEasing), label = "progress")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = OnboardingHorizontalPadding, top = 4.dp)
            .height(TopBarHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            val backDescription = stringResource(R.string.register_back)
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(BackButtonSize)
                    .semantics { contentDescription = backDescription },
            ) {
                BackChevronIcon(color = colors.onSurface)
            }
        } else {
            Spacer(Modifier.width(BackButtonSize))
        }
        Spacer(Modifier.width(16.dp))
        Box(
            Modifier
                .weight(1f)
                .height(ProgressHeight)
                .background(colors.outlineVariant, CircleShape)
                .drawBehind {
                    drawRoundRect(
                        color = colors.onSurface,
                        size = Size(size.width * filled.value, size.height),
                        cornerRadius = CornerRadius(size.height / 2f),
                    )
                },
        )
        Spacer(Modifier.width(18.dp))
        Text(
            text = stringResource(R.string.onboarding_step_counter, step, StepCount),
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                letterSpacing = 1.2.sp,
                fontFeatureSettings = "tnum",
            ),
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun OnboardingHeader(title: String, description: String, progress: Float, modifier: Modifier = Modifier) {
    val isCompact = isCompactHeight()
    val typography = MaterialTheme.typography
    val colors = MaterialTheme.colorScheme
    val slidePx = with(LocalDensity.current) { EnterSlide.roundToPx() }
    AnimatedContent(
        targetState = HeaderContent(title, description, progress),
        transitionSpec = {
            val direction = if (targetState.progress >= initialState.progress) 1 else -1
            val enter = tween<Float>(OnboardingEnterMillis, easing = OnboardingEnterEasing)
            (fadeIn(enter) + slideInHorizontally(tween(OnboardingEnterMillis, easing = OnboardingEnterEasing)) { slidePx * direction })
                .togetherWith(fadeOut(tween(HeaderExitMillis)))
                .using(null)
        },
        contentKey = { it.title },
        label = "header",
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = OnboardingHorizontalPadding)
            .padding(top = if (isCompact) 8.dp else 22.dp),
    ) { header ->
        Column(Modifier.fillMaxWidth()) {
            Text(
                text = header.title,
                style = (if (isCompact) typography.headlineMedium else typography.headlineLarge)
                    .copy(lineBreak = LineBreak.Heading),
                color = colors.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = header.description,
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
                minLines = 2,
                modifier = Modifier.widthIn(max = DescriptionMaxWidth),
            )
        }
    }
}

private data class HeaderContent(val title: String, val description: String, val progress: Float)

@Composable
private fun OnboardingButton(text: String, isEnabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(if (isPressed) PressedButtonScale else 1f, label = "press")
    val readiness by animateFloatAsState(if (isEnabled) 1f else 0f, tween(ButtonColorMillis), label = "ready")
    val container = lerp(colors.onSurface.copy(alpha = DisabledContainerAlpha), colors.inverseSurface, readiness)
    val textColor = lerp(colors.onSurface.copy(alpha = DisabledContentAlpha), colors.inverseOnSurface, readiness)
    Button(
        onClick = onClick,
        enabled = isEnabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = textColor,
            disabledContainerColor = container,
            disabledContentColor = textColor,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = OnboardingHorizontalPadding)
            .padding(top = 12.dp, bottom = if (isCompactHeight()) 12.dp else 18.dp)
            .height(ButtonHeight)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
    }
}
