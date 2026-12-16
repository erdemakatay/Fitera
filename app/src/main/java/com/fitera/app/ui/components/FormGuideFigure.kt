package com.fitera.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Birimler: tanıtım 2. adım görselinin pikselleri (1 birim ≈ 1,2 dp), figürün sınır kutusuna göre.
private const val FIGURE_UNITS_W = 138f
private const val FIGURE_UNITS_H = 248f
private const val LABEL_ANGLE = -20f

/** Görseldeki boyut; alan daralırsa figür oranını koruyarak küçülür. */
val FormGuideFigureMaxHeight = 298.dp
const val FormGuideFigureAspect = FIGURE_UNITS_W / FIGURE_UNITS_H

private val HeadCenter = Offset(72.25f, 20.25f)
private val SpineTop = Offset(72.3f, 48f)
private val SpineBottom = Offset(72.3f, FIGURE_UNITS_H)
private val Hip = Offset(7.5f, 145.75f)
private val Shoulder = Offset(87f, 115f)
private val Knee = Offset(58f, 200.75f)
private val Foot = Offset(73f, FIGURE_UNITS_H)
private val Wrist = Offset(87f, 198.25f)
private val HandCenter = Offset(118f, 104.5f)
private val ForearmEnd = Offset(102.2f, 109.9f)
private val GuideStart = Offset(0.5f, 125.75f)
private val GuideEnd = Offset(79.25f, 97f)
private val PathStart = Offset(71.75f, 134.5f)
private val PathEnd = Offset(80.5f, 190.75f)
private val LabelBaselineStart = Offset(1.75f, 99.5f)

/**
 * Tanıtım 2. adımındaki form rehberi figürü: koyu gövde çubuğu ve baş halkası, açık uzuvlar,
 * vurgu renginde eklemler, odak halkası, "sırt düz" kılavuz çizgisi ve hareket yolu.
 * Renkler temadan gelir (decisions.md → "Tanıtım ekranı"). Dekoratiftir.
 */
@Composable
fun FormGuideFigure(
    backStraightLabel: String,
    modifier: Modifier = Modifier,
) {
    val structure = MaterialTheme.colorScheme.outline
    val limb = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary
    // Görselde etiket ≈ 77 dp uzunluğunda, büyük harf yüksekliği ≈ 9 dp
    val labelStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, letterSpacing = 3.5.sp)
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.aspectRatio(FormGuideFigureAspect, matchHeightConstraintsFirst = true)) {
        val unit = size.width / FIGURE_UNITS_W
        scale(scale = unit, pivot = Offset.Zero) {
            clipRect(right = FIGURE_UNITS_W, bottom = FIGURE_UNITS_H) {
                drawFigure(structure = structure, limb = limb, accent = accent)
            }
        }

        val label = textMeasurer.measure(backStraightLabel, style = labelStyle)
        val pivot = LabelBaselineStart * unit
        rotate(degrees = LABEL_ANGLE, pivot = pivot) {
            drawText(label, color = accent, topLeft = Offset(pivot.x, pivot.y - label.firstBaseline))
        }
    }
}

private fun DrawScope.drawFigure(structure: Color, limb: Color, accent: Color) {
    drawLine(structure, SpineTop, SpineBottom, strokeWidth = 10f, cap = StrokeCap.Round)
    drawCircle(structure, radius = 17.2f, center = HeadCenter, style = Stroke(width = 5.6f))

    drawLine(limb, Hip, Knee, strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(limb, Knee, Foot, strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(limb, Hip, Shoulder, strokeWidth = 9f, cap = StrokeCap.Round)
    drawLine(limb, Shoulder, Wrist, strokeWidth = 5.5f, cap = StrokeCap.Round)
    drawLine(limb, Shoulder, ForearmEnd, strokeWidth = 5.5f, cap = StrokeCap.Round)
    drawCircle(limb, radius = 16.7f, center = HandCenter, style = Stroke(width = 5.4f))

    drawLine(
        accent, GuideStart, GuideEnd, strokeWidth = 1.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.5f, 3f)),
    )
    drawLine(
        accent.copy(alpha = 0.7f), PathStart, PathEnd, strokeWidth = 1.2f, cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 5f)),
    )

    drawCircle(accent, radius = 22.4f, center = Wrist, style = Stroke(width = 2f))
    drawCircle(accent, radius = 4f, center = Hip)
    drawCircle(accent, radius = 4f, center = Knee)
    drawCircle(accent, radius = 3f, center = Wrist)
}
