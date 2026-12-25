package com.fitera.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fitera.app.R
import java.text.NumberFormat
import java.util.Locale

internal val ModuleContentStart = 15.dp
internal val ModuleContentTop = 14.dp

private const val TintAlpha = 0.175f
private const val TintSaturation = 1.55f

private val CardShape = RoundedCornerShape(22.dp)
private val CardMinHeight = 98.dp
private val CardBottomPadding = 12.dp
private val HeaderValueGap = 12.dp
private val TextRoom = 102.dp
private val ValueChartGap = 6.dp
private val ChartMinSize = 62.dp
private val ChartMargin = 18.dp
private val ChartEndPadding = 14.dp
private val GlowRadius = 104.dp
private const val GlowStretch = 1.25f

private val ChipSize = 26.dp
private val ChipShape = RoundedCornerShape(8.dp)
private val ChipTitleGap = 9.dp

@Composable
fun ModuleCard(
    title: String,
    color: Color,
    chart: DotChartShape,
    fraction: Float?,
    value: AnnotatedString?,
    emptyText: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Layout(
        content = {
            ModuleHeader(title, color, icon = icon)
            if (value != null) ModuleValueText(value) else ModuleHint(emptyText)
            DotChart(chart, fraction ?: 0f, color)
        },
        modifier = modifier
            .moduleSurface(color)
            .semantics(mergeDescendants = true) {},
    ) { (header, text, dots), constraints ->
        val width = constraints.maxWidth
        val minHeight = maxOf(constraints.minHeight, CardMinHeight.roundToPx())
        val dotsSize = chartSize(width.toDp(), minHeight.toDp(), fontScale).roundToPx()
        val dotsX = width - ChartEndPadding.roundToPx() - dotsSize
        val textX = ModuleContentStart.roundToPx()
        val textConstraints = Constraints(maxWidth = (dotsX - ValueChartGap.roundToPx() - textX).coerceAtLeast(0))
        val headerPlaceable = header.measure(textConstraints)
        val textPlaceable = text.measure(textConstraints)
        val dotsPlaceable = dots.measure(Constraints.fixed(dotsSize, dotsSize))

        val headerY = ModuleContentTop.roundToPx()
        val textBottom = CardBottomPadding.roundToPx()
        val textsHeight = headerPlaceable.height + HeaderValueGap.roundToPx() + textPlaceable.height
        val height = maxOf(minHeight, headerY + textsHeight + textBottom)
        layout(width, height) {
            headerPlaceable.placeRelative(textX, headerY)
            textPlaceable.placeRelative(textX, height - textBottom - textPlaceable.height)
            dotsPlaceable.placeRelative(dotsX, (height - dotsSize) / 2)
        }
    }
}

internal fun chartSize(cardWidth: Dp, cardHeight: Dp, fontScale: Float): Dp {
    val room = cardWidth - ModuleContentStart - TextRoom * fontScale - ValueChartGap - ChartEndPadding
    return minOf(cardHeight - ChartMargin * 2, room).coerceAtLeast(ChartMinSize)
}

@Composable
internal fun Modifier.moduleSurface(color: Color): Modifier {
    val colors = MaterialTheme.colorScheme
    return clip(CardShape)
        .background(colors.surfaceContainer)
        .drawWithCache {
            val corner = Offset(size.width, 0f)
            val tint = color.tint()
            val glow = Brush.radialGradient(
                colors = listOf(tint, tint.copy(alpha = 0f)),
                center = corner,
                radius = GlowRadius.toPx(),
            )
            onDrawBehind { scale(GlowStretch, scaleY = 1f, pivot = corner) { drawRect(glow) } }
        }
        .border(1.dp, colors.surfaceContainerHighest, CardShape)
}

@Composable
internal fun ModuleHeader(title: String, color: Color, modifier: Modifier = Modifier, icon: @Composable () -> Unit) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ChipTitleGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(ChipSize)
                .background(color.tint(), ChipShape),
        ) {
            icon()
        }
        FittedText(
            text = AnnotatedString(title),
            style = MaterialTheme.typography.titleSmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}

private fun Color.tint(): Color {
    val peak = maxOf(red, green, blue)
    fun saturate(channel: Float) = (peak - (peak - channel) * TintSaturation).coerceAtLeast(0f)
    return copy(alpha = TintAlpha, red = saturate(red), green = saturate(green), blue = saturate(blue))
}

@Composable
internal fun ModuleValueText(value: AnnotatedString, modifier: Modifier = Modifier) {
    FittedText(
        text = value,
        style = MaterialTheme.typography.headlineMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 28.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.08).em,
        ),
        modifier = modifier,
    )
}

@Composable
internal fun ModuleHint(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.withFullLines,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
fun moduleValue(vararg parts: Pair<String, String>): AnnotatedString {
    val unitStyle = SpanStyle(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 0.445.em,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.em,
    )
    return buildAnnotatedString {
        parts.forEachIndexed { index, (number, unit) ->
            append(number)
            withStyle(unitStyle) { append(if (index < parts.lastIndex) " $unit " else " $unit") }
        }
    }
}

@Composable
fun rememberNumberFormat(maxDecimals: Int = 0): NumberFormat {
    val languageTag = stringResource(R.string.app_locale)
    return remember(languageTag, maxDecimals) {
        NumberFormat.getNumberInstance(Locale.forLanguageTag(languageTag)).apply { maximumFractionDigits = maxDecimals }
    }
}

internal val TextStyle.withFullLines: TextStyle
    get() = copy(lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None))

@Composable
internal fun FittedText(text: AnnotatedString, style: TextStyle, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        style = style.withFullLines,
        modifier = modifier,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = style.fontSize / 2, maxFontSize = style.fontSize),
    )
}
