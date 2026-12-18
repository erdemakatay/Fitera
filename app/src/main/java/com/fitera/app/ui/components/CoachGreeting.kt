package com.fitera.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Koç, tanıtımın 1. adımındakinin (167 × 225 dp) %72'si; disk ve ilk üç halka aynı oranla küçültüldü
// (tanıtım: disk 75 dp, halkalar 120 / 167 / 217 dp, saydamlıklar aynı).
private val RobotWidth = 120.dp
private val RobotHeight = 162.dp
private val BubbleToRobotGap = 10.dp
private val BubbleMaxWidth = 280.dp
private val BubbleHorizontalPadding = 16.dp
private val BubbleVerticalPadding = 12.dp
// Balon koçun üstünde ortalı durur; köşeler eşit yuvarlak (yan yerleşimdeki sivri köşe koçu gösteriyordu).
private val BubbleShape = RoundedCornerShape(14.dp)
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
 * Koç selamı: ortada, üstünde konuşma balonu olan el sallayan koç ve ondan yayılan halkalar (tanıtımın
 * 1. adımındaki motif). Balon, ana sayfadaki "Koçundan not" kartı gibi vurgu tonlu zemindedir. Verilen alanın
 * tamamını kaplar; balon + koç grubu alanın ortasındadır, halkalar koçun merkezinden yayılır. Giriş ve şifre
 * sıfırlama ekranlarının başında, [AuthHeroScaffold] içinde kullanılır (decisions.md → "Giriş ekranı").
 */
@Composable
fun CoachGreeting(@StringRes message: Int, modifier: Modifier = Modifier) {
    var groupHeightPx by remember { mutableIntStateOf(0) }
    Box(modifier = modifier.fillMaxWidth()) {
        CoachRings(
            groupHeightPx = { groupHeightPx },
            modifier = Modifier.matchParentSize(),
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = AuthContentHorizontalPadding)
                .onSizeChanged { groupHeightPx = it.height },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(message),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(max = BubbleMaxWidth)
                    .background(MaterialTheme.colorScheme.primaryContainer, BubbleShape)
                    .border(BubbleBorderWidth, MaterialTheme.colorScheme.primary.copy(alpha = BubbleBorderAlpha), BubbleShape)
                    .padding(horizontal = BubbleHorizontalPadding, vertical = BubbleVerticalPadding),
            )
            Spacer(Modifier.height(BubbleToRobotGap))
            CoachRobot(modifier = Modifier.size(RobotWidth, RobotHeight))
        }
    }
}

/**
 * Koçun merkezinden yayılan disk ve halkalar; alanın dışına taşmaz, üst ve alt kenarda kaybolur.
 * Grup (balon + koç) alanda dikey ortalı ve koç grubun en altında olduğundan koçun merkezi,
 * alan merkezinin (grup yüksekliği − koç yüksekliği) / 2 altındadır. Yükseklik çizim anında okunur.
 */
@Composable
private fun CoachRings(groupHeightPx: () -> Int, modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = modifier.graphicsLayer {
            // Kenar maskesi yalnızca halkalara uygulansın diye ayrı katmanda çizilir; katman dışı kırpılır.
            compositingStrategy = CompositingStrategy.Offscreen
            clip = true
        },
    ) {
        val robotCenterBelowAreaCenter = ((groupHeightPx() - RobotHeight.toPx()) / 2f).coerceAtLeast(0f)
        val center = Offset(
            x = size.width / 2f,
            y = size.height / 2f + robotCenterBelowAreaCenter + RingCenterBelowRobotCenter.toPx(),
        )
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
