package com.fitera.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitera.app.ui.theme.fitera

// Birimler: tanıtım 2. adım görselinin pikselleri (1 birim ≈ 1,2 dp), kartın sol üst köşesine göre.
private const val CARD_UNITS = 52f
private const val AXIS = CARD_UNITS / 2
private const val SILHOUETTE_ALPHA = 0.32f
private const val SEAM_WIDTH = 1.1f

private val CardSize = 62.dp
private val CardShape = RoundedCornerShape(10.dp)
private val SlotWidth = 75.dp
private val LabelGap = 6.dp

/** Göğüs kasının vurgulanan bölgesi. Şimdilik yalnızca tanıtımda kullanılır. */
enum class ChestRegion { MID_LOWER, UPPER, INNER }

/**
 * Önden gövde silueti, göğsün bir bölgesi kas vurgusu renginde; altında bölge adı.
 * Silüet ve kart temadan, vurgu `fitera.muscleHighlight`'tan gelir.
 */
@Composable
fun ChestMuscleThumbnail(
    region: ChestRegion,
    label: String,
    modifier: Modifier = Modifier,
) {
    val silhouette = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = SILHOUETTE_ALPHA)
    val seam = MaterialTheme.colorScheme.surfaceContainer
    val highlight = MaterialTheme.fitera.muscleHighlight

    Column(
        modifier = modifier.width(SlotWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LabelGap),
    ) {
        Canvas(
            modifier = Modifier
                .size(CardSize)
                .clip(CardShape)
                .background(seam),
        ) {
            scale(scale = size.width / CARD_UNITS, pivot = Offset.Zero) {
                drawSilhouette(silhouette, seam)
                drawHighlight(region, highlight)
                drawSeams(seam)
            }
        }
        Text(
            text = label,
            // Küçük kırmızı metin koyu zeminde Regular'da ince kalıyor; Medium ile daha net okunur.
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.sp),
            color = highlight,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/** Sol yarının noktalarını dikey eksene göre aynalar. */
private fun mirrorX(x: Float) = CARD_UNITS - x

private fun DrawScope.drawSilhouette(fill: Color, seam: Color) {
    drawOval(fill, topLeft = Offset(20.25f, 1f), size = Size(12f, 13.6f))
    val body = Path().apply {
        moveTo(22f, 15.8f)
        lineTo(14.5f, 21.5f)
        quadraticTo(8f, 21.5f, 6f, 24.5f)
        lineTo(3.5f, 44f)
        lineTo(4.5f, CARD_UNITS)
        lineTo(mirrorX(4.5f), CARD_UNITS)
        lineTo(mirrorX(3.5f), 44f)
        lineTo(mirrorX(6f), 24.5f)
        quadraticTo(mirrorX(8f), 21.5f, mirrorX(14.5f), 21.5f)
        lineTo(mirrorX(22f), 15.8f)
        close()
    }
    drawPath(body, fill)
    // Baş ile omuz arasındaki boyun boşluğu
    drawLine(seam, Offset(20f, 15.2f), Offset(mirrorX(20f), 15.2f), strokeWidth = SEAM_WIDTH)
}

/** Sol göğüs kası; sağdaki `mirrorX` ile. Üst kenar köprücük çizgisi, alt kenar kavisli. */
private fun pec(mirrored: Boolean): Path {
    val x: (Float) -> Float = if (mirrored) ::mirrorX else { v -> v }
    return Path().apply {
        moveTo(x(25f), 25.7f)
        lineTo(x(25f), 35.7f)
        quadraticTo(x(22.5f), 37.4f, x(19.3f), 36.9f)
        quadraticTo(x(14f), 36.2f, x(12.5f), 33f)
        lineTo(x(12.5f), 27.2f)
        quadraticTo(x(17f), 25.6f, x(25f), 25.7f)
        close()
    }
}

private fun DrawScope.drawHighlight(region: ChestRegion, color: Color) {
    val (left, top, right, bottom) = when (region) {
        ChestRegion.MID_LOWER -> listOf(0f, 30.1f, CARD_UNITS, CARD_UNITS)
        ChestRegion.UPPER -> listOf(0f, 0f, CARD_UNITS, 30.5f)
        ChestRegion.INNER -> listOf(20.5f, 0f, mirrorX(20.5f), CARD_UNITS)
    }
    clipRect(left, top, right, bottom) {
        drawPath(pec(mirrored = false), color)
        drawPath(pec(mirrored = true), color)
    }
}

/** Kas ayrım çizgileri: orta hat, kol-gövde ayrımı, göğüs alt kenarı ve karın kasları. */
private fun DrawScope.drawSeams(seam: Color) {
    fun mirrored(a: Offset, b: Offset) {
        drawLine(seam, a, b, strokeWidth = SEAM_WIDTH)
        drawLine(seam, Offset(mirrorX(a.x), a.y), Offset(mirrorX(b.x), b.y), strokeWidth = SEAM_WIDTH)
    }
    drawLine(seam, Offset(AXIS, 16f), Offset(AXIS, CARD_UNITS), strokeWidth = SEAM_WIDTH * 1.4f)
    mirrored(Offset(11f, 23.5f), Offset(12.3f, 29f))
    mirrored(Offset(12.3f, 29f), Offset(13.6f, CARD_UNITS))
    mirrored(Offset(12.5f, 27.2f), Offset(AXIS, 25.4f))
    mirrored(Offset(12.5f, 33f), Offset(19.3f, 37.3f))
    mirrored(Offset(19.3f, 37.3f), Offset(AXIS, 36.2f))
    mirrored(Offset(19.6f, 37.3f), Offset(19.6f, CARD_UNITS))
}
