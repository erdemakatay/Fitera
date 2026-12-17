package com.fitera.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Küçük çizgi ikonlar. Projede ikon kütüphanesi yok (material-icons-core yalnızca dolaylı geliyor, göz ikonu
// yalnızca extended pakette); ikonlar logo ve figürler gibi Canvas'ta çizilir. Koordinatlar 24 birimlik kutuya göredir.
// Dekoratiftir: erişilebilirlik metni ikonu saran tıklanabilir öğede verilir.

private const val GridUnits = 24f
private val DefaultIconSize = 24.dp
private val DefaultStrokeWidth = 1.6.dp

/** Geri oku ("<"). Kayıt ekranı üst barında. */
@Composable
fun BackChevronIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LineIcon(modifier, size) { u, stroke ->
        drawPath(
            path = Path().apply {
                moveTo(14.5f * u, 6f * u)
                lineTo(8.5f * u, 12f * u)
                lineTo(14.5f * u, 18f * u)
            },
            color = color,
            style = stroke,
        )
    }
}

/** Göz ikonu; [crossed] `true` ise üstü çizili (şifre görünürken "gizle" anlamında). */
@Composable
fun EyeIcon(color: Color, crossed: Boolean, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LineIcon(modifier, size) { u, stroke ->
        val eye = Path().apply {
            moveTo(2.5f * u, 12f * u)
            quadraticTo(12f * u, 3f * u, 21.5f * u, 12f * u)
            quadraticTo(12f * u, 21f * u, 2.5f * u, 12f * u)
            close()
        }
        drawPath(eye, color = color, style = stroke)
        drawCircle(color = color, radius = 3f * u, center = Offset(12f * u, 12f * u), style = stroke)
        if (crossed) {
            drawLine(
                color = color,
                start = Offset(4f * u, 4f * u),
                end = Offset(20f * u, 20f * u),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        }
    }
}

/** Onay işareti. Onay kutusunun içinde. */
@Composable
fun CheckMarkIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize, strokeWidth: Dp = 2.4.dp) {
    LineIcon(modifier, size, strokeWidth) { u, stroke ->
        drawPath(
            path = Path().apply {
                moveTo(5.5f * u, 12.5f * u)
                lineTo(10f * u, 17f * u)
                lineTo(18.5f * u, 7.5f * u)
            },
            color = color,
            style = stroke,
        )
    }
}

/** Kapat ("×"). Hukuki metin sheet'inin başlığında. */
@Composable
fun CloseIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LineIcon(modifier, size) { u, stroke ->
        drawLine(color, Offset(6f * u, 6f * u), Offset(18f * u, 18f * u), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(18f * u, 6f * u), Offset(6f * u, 18f * u), stroke.width, StrokeCap.Round)
    }
}

/** "Google ile devam et" butonundaki çember içinde "G" yerine çizilen işaret: çember + G kancası. */
@Composable
fun GoogleMarkIcon(color: Color, modifier: Modifier = Modifier, size: Dp = DefaultIconSize) {
    LineIcon(modifier, size, strokeWidth = 1.4.dp) { u, stroke ->
        drawCircle(color = color, radius = 10.5f * u, center = Offset(12f * u, 12f * u), style = stroke)
        val g = Path().apply {
            arcTo(
                rect = Rect(Offset(12f * u, 12f * u), 5f * u),
                startAngleDegrees = -40f,
                sweepAngleDegrees = -280f,
                forceMoveTo = true,
            )
            moveTo(12.2f * u, 12f * u)
            lineTo(17f * u, 12f * u)
            lineTo(17f * u, 13.6f * u)
        }
        drawPath(g, color = color, style = stroke)
    }
}

@Composable
private fun LineIcon(
    modifier: Modifier,
    size: Dp,
    strokeWidth: Dp = DefaultStrokeWidth,
    draw: DrawScope.(unit: Float, stroke: Stroke) -> Unit,
) {
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / GridUnits
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        draw(unit, stroke)
    }
}
