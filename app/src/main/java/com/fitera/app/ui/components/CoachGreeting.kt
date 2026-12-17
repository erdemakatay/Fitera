package com.fitera.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Koç, tanıtımın 1. adımındakinin (167 × 225 dp) %72'si; disk ve ilk üç halka aynı oranla küçültüldü
// (tanıtım: disk 75 dp, halkalar 120 / 167 / 217 dp, saydamlıklar aynı).
private val RobotWidth = 120.dp
private val RobotHeight = 162.dp
private val GreetingHeight = 170.dp
private val RobotToBubbleGap = 10.dp
private val BubbleTopPadding = 14.dp
private val BubbleMaxWidth = 213.dp
private val BubbleHorizontalPadding = 14.dp
private val BubbleVerticalPadding = 12.dp
// Koça bakan üst köşe sivri: balon koçun başından çıkar.
private val BubbleShape = RoundedCornerShape(topStart = 4.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 14.dp)
private val BubbleBorderWidth = 1.dp
private const val BubbleBorderAlpha = 0.28f
private val RingStrokeWidth = 1.dp
private val DiscRadius = 54.dp
private const val DiscFillAlpha = 0.06f
private const val DiscEdgeAlpha = 0.22f
private val Rings = listOf(
    // Tanıtımdaki üç halkanın ölçekli hâli
    86.dp to 0.10f,
    120.dp to 0.06f,
    156.dp to 0.05f,
    // Formun üstündeki boş alanı dolduran dış halkalar (aralık ve saydamlık aynı eğilimle sürer)
    196.dp to 0.04f,
    240.dp to 0.035f,
    288.dp to 0.03f,
)
// Tanıtımda halkaların merkezi koçun merkezinin 11 dp altında; ölçekli karşılığı.
private val RingCenterBelowRobotCenter = 8.dp
// Halkalar alanın üst ve alt kenarına yaklaştıkça bu oranda yumuşakça kaybolur (kesik çizgi görünmez).
private const val RingFadeFraction = 0.18f

/**
 * Koç selamı: el sallayan koç, ondan yayılan halkalar (tanıtımın 1. adımındaki motif) ve koçun konuşma
 * balonu. Balon, ana sayfadaki "Koçundan not" kartı gibi vurgu tonlu zemindedir. Verilen alanın tamamını
 * kaplar; koç dikeyde ortalanır, halkalar alanı doldurur. Giriş ve şifre sıfırlama ekranlarının başında,
 * [AuthHeroScaffold] içinde kullanılır (decisions.md → "Giriş ekranı").
 */
@Composable
fun CoachGreeting(@StringRes message: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        CoachRings(
            robotCenterX = AuthContentHorizontalPadding + RobotWidth / 2,
            modifier = Modifier.matchParentSize(),
        )
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = AuthContentHorizontalPadding)
                .height(GreetingHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CoachRobot(modifier = Modifier.size(RobotWidth, RobotHeight))
            Spacer(Modifier.width(RobotToBubbleGap))
            Text(
                text = stringResource(message),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.Top)
                    .padding(top = BubbleTopPadding)
                    .widthIn(max = BubbleMaxWidth)
                    .background(MaterialTheme.colorScheme.primaryContainer, BubbleShape)
                    .border(BubbleBorderWidth, MaterialTheme.colorScheme.primary.copy(alpha = BubbleBorderAlpha), BubbleShape)
                    .padding(horizontal = BubbleHorizontalPadding, vertical = BubbleVerticalPadding),
            )
        }
    }
}

/** Koçun merkezinden yayılan disk ve halkalar; alanın dışına taşmaz, üst ve alt kenarda kaybolur. */
@Composable
private fun CoachRings(robotCenterX: Dp, modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = modifier.graphicsLayer {
            // Kenar maskesi yalnızca halkalara uygulansın diye ayrı katmanda çizilir; katman dışı kırpılır.
            compositingStrategy = CompositingStrategy.Offscreen
            clip = true
        },
    ) {
        val center = Offset(robotCenterX.toPx(), size.height / 2f + RingCenterBelowRobotCenter.toPx())
        val stroke = Stroke(width = RingStrokeWidth.toPx())
        drawCircle(accent.copy(alpha = DiscFillAlpha), radius = DiscRadius.toPx(), center = center)
        drawCircle(accent.copy(alpha = DiscEdgeAlpha), radius = DiscRadius.toPx(), center = center, style = stroke)
        Rings.forEach { (radius, alpha) ->
            drawCircle(accent.copy(alpha = alpha), radius = radius.toPx(), center = center, style = stroke)
        }
        // Saydamlık maskesi: yalnızca alfa kanalı kullanılır, bu renkler ekranda görünmez.
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                RingFadeFraction to Color.Black,
                1f - RingFadeFraction to Color.Black,
                1f to Color.Transparent,
            ),
            blendMode = BlendMode.DstIn,
        )
    }
}
