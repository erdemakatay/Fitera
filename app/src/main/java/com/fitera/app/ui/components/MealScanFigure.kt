package com.fitera.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Birimler: tanıtım 3. adım görselinin pikselleri (1 birim ≈ 1,13 dp), tabağın merkezine göre.
private const val FIGURE_UNITS_W = 294f
private const val FIGURE_UNITS_H = 286f

/** Görseldeki boyut; alan daralırsa figür oranını koruyarak küçülür. */
val MealScanFigureMaxHeight = 324.dp
const val MealScanFigureAspect = FIGURE_UNITS_W / FIGURE_UNITS_H

// Yemek ve tabak bir görsel varlık gibi ele alınır: renkler görselden örneklendi (robot gibi).
private val PlateRim = Color(0xFFECE8E0)
private val PlateHighlight = Color(0xFFFAF5ED)
private val PlateWell = Color(0xFFF4F1EA)
private val PlateWellEdge = Color(0xFFE2DDD4)
private val Bulgur = Color(0xFFD8B676)
private val BulgurGrain = Color(0xFFB6904C)
private val Salmon = Color(0xFFE8896A)
private val SalmonGrill = Color(0xFFB95E41)
private val Lemon = Color(0xFFF2D06B)
private val LeafLight = Color(0xFF89B075)
private val LeafMid = Color(0xFF6E9A5B)
private val LeafDark = Color(0xFF558342)

private const val RING_RADIUS = 143f
private const val RING_STROKE = 1.2f
private const val RING_DASH = 3f
private const val RING_GAP = 6f
private const val RING_ALPHA = 0.45f

private const val PLATE_RADIUS = 104f
private const val WELL_RADIUS = 81f
private const val PLATE_SHADOW_ALPHA = 0.6f
private val PlateShadowOffset = Offset(0f, 4f)

private val BulgurCenter = Offset(-33f, 16f)
private val BulgurRadii = Size(42f, 35f)
private val BulgurGrains = listOf(
    Offset(-30f, -2f), Offset(-46f, 5f), Offset(-19f, 13f), Offset(-40f, 25f), Offset(-23f, 31f),
)
private const val GRAIN_RADIUS = 1.6f

private val SalmonCenter = Offset(28.5f, -22f)
private val SalmonSize = Size(62f, 41f)
private const val SALMON_ANGLE = -22f
private const val SALMON_CORNER = 7f
private val SalmonGrillOffsets = listOf(-22f, -7.5f, 7.5f, 22f)
private const val GRILL_INSET = 6f
private const val GRILL_WIDTH = 2.5f

private const val LINE_ALPHA = 0.6f
private const val LINE_WIDTH = 1f
private const val DOT_RADIUS = 3f

// Etiket çizgisinin tabaktaki noktası ve çipin kenarındaki ucu.
private val SalmonDot = Offset(27f, -22f)
private val SalmonAnchor = Offset(75f, -87f)
private val BulgurDot = BulgurCenter
private val BulgurAnchor = Offset(-95f, 107f)
private val RocketDot = Offset(35f, 44f)
private val RocketAnchor = Offset(86f, 107f)

// Çip merkezleri; sıra, içerikteki çiplerin sırasıdır (somon, bulgur, roka).
private val ChipCenters = listOf(Offset(99.5f, -98.5f), Offset(-99.5f, 119f), Offset(96f, 118.5f))

private val ChipHeight = 27.dp
private val ChipHorizontalPadding = 18.dp
// Görselde "Bulgur · %88" ≈ 67 dp genişliğinde
private val ChipFontSize = 11.sp
private const val CHIP_TEXT_ALPHA = 0.85f
private const val UNCERTAIN_BORDER_ALPHA = 0.55f

/**
 * Tanıtım 3. adımındaki yemek tanıma çizimi: kesikli halka içinde tabak (bulgur, somon, limon,
 * roka) ve her yemeğe çizgiyle bağlı tanıma çipleri. Roka çipi düşük güveni göstermek için vurgu
 * renginde çizilir. Halka, çizgiler ve çipler temadan; tabak ve yemekler görselden örneklenmiş
 * sabit renklerdir (decisions.md → "Tanıtım ekranı"). Dekoratiftir.
 */
@Composable
fun MealScanFigure(
    salmonLabel: String,
    bulgurLabel: String,
    rocketLabel: String,
    modifier: Modifier = Modifier,
) {
    val accent = MaterialTheme.colorScheme.primary

    Layout(
        content = {
            Canvas(modifier = Modifier) {
                val unit = size.width / FIGURE_UNITS_W
                translate(left = size.width / 2, top = size.height / 2) {
                    scale(scale = unit, pivot = Offset.Zero) {
                        drawMeal(accent)
                    }
                }
            }
            FoodChip(salmonLabel)
            FoodChip(bulgurLabel)
            FoodChip(rocketLabel, uncertain = true)
        },
        modifier = modifier.aspectRatio(MealScanFigureAspect, matchHeightConstraintsFirst = true),
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val unit = width / FIGURE_UNITS_W
        val canvas = measurables.first().measure(Constraints.fixed(width, height))
        val chips = measurables.drop(1).map { it.measure(Constraints()) }

        layout(width, height) {
            canvas.place(0, 0)
            chips.forEachIndexed { index, chip ->
                val center = ChipCenters[index]
                chip.place(
                    x = (width / 2f + center.x * unit - chip.width / 2f).roundToInt(),
                    y = (height / 2f + center.y * unit - chip.height / 2f).roundToInt(),
                )
            }
        }
    }
}

@Composable
private fun FoodChip(label: String, uncertain: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = label,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = ChipFontSize),
        color = if (uncertain) colors.primary else colors.onSurface.copy(alpha = CHIP_TEXT_ALPHA),
        maxLines = 1,
        modifier = Modifier
            .height(ChipHeight)
            .background(colors.surfaceContainer, CircleShape)
            .border(
                width = 1.dp,
                color = if (uncertain) colors.primary.copy(alpha = UNCERTAIN_BORDER_ALPHA) else colors.outlineVariant,
                shape = CircleShape,
            )
            .padding(horizontal = ChipHorizontalPadding)
            .wrapContentHeight(Alignment.CenterVertically),
    )
}

private fun DrawScope.drawMeal(accent: Color) {
    drawCircle(
        color = accent.copy(alpha = RING_ALPHA),
        radius = RING_RADIUS,
        center = Offset.Zero,
        style = Stroke(width = RING_STROKE, pathEffect = PathEffect.dashPathEffect(floatArrayOf(RING_DASH, RING_GAP))),
    )
    drawPlate()
    drawBulgur()
    drawSalmon()
    drawLemon()
    drawLeaf(center = Offset(52f, 26.5f), angle = 9f, length = 32f, width = 12f, color = LeafLight)
    drawLeaf(center = Offset(28f, 30f), angle = -9f, length = 32f, width = 14f, color = LeafMid)
    drawLeaf(center = Offset(37f, 45.5f), angle = -19f, length = 33f, width = 10f, color = LeafDark)

    val line = accent.copy(alpha = LINE_ALPHA)
    listOf(SalmonDot to SalmonAnchor, BulgurDot to BulgurAnchor, RocketDot to RocketAnchor).forEach { (dot, anchor) ->
        drawLine(color = line, start = dot, end = anchor, strokeWidth = LINE_WIDTH)
        drawCircle(color = accent, radius = DOT_RADIUS, center = dot)
    }
}

private fun DrawScope.drawPlate() {
    drawCircle(color = Color.Black.copy(alpha = PLATE_SHADOW_ALPHA), radius = PLATE_RADIUS + 2f, center = PlateShadowOffset)
    drawCircle(color = PlateRim, radius = PLATE_RADIUS, center = Offset.Zero)
    drawCircle(color = PlateHighlight, radius = PLATE_RADIUS - 0.5f, center = Offset.Zero, style = Stroke(width = 1f))
    drawCircle(color = PlateWell, radius = WELL_RADIUS, center = Offset.Zero)
    drawCircle(color = PlateWellEdge, radius = WELL_RADIUS, center = Offset.Zero, style = Stroke(width = 1.5f))
}

private fun DrawScope.drawBulgur() {
    drawOval(
        color = Bulgur,
        topLeft = BulgurCenter - Offset(BulgurRadii.width, BulgurRadii.height),
        size = BulgurRadii * 2f,
    )
    BulgurGrains.forEach { drawCircle(color = BulgurGrain, radius = GRAIN_RADIUS, center = it) }
}

/** Somon: döndürülmüş yuvarlak köşeli dikdörtgen, uzun kenara dik ızgara izleri. */
private fun DrawScope.drawSalmon() {
    rotate(degrees = SALMON_ANGLE, pivot = SalmonCenter) {
        drawRoundRect(
            color = Salmon,
            topLeft = SalmonCenter - Offset(SalmonSize.width / 2, SalmonSize.height / 2),
            size = SalmonSize,
            cornerRadius = CornerRadius(SALMON_CORNER),
        )
        val halfHeight = SalmonSize.height / 2 - GRILL_INSET
        SalmonGrillOffsets.forEach { dx ->
            drawLine(
                color = SalmonGrill,
                start = SalmonCenter + Offset(dx, -halfHeight),
                end = SalmonCenter + Offset(dx, halfHeight),
                strokeWidth = GRILL_WIDTH,
                cap = StrokeCap.Round,
            )
        }
    }
}

/** Limon dilimi: sol kenarı kabuk gibi kavisli üçgen. */
private fun DrawScope.drawLemon() {
    val path = Path().apply {
        moveTo(73f, -11f)
        quadraticTo(61f, -8f, 57f, 0f)
        lineTo(80f, 9f)
        quadraticTo(84f, -4f, 73f, -11f)
        close()
    }
    drawPath(path = path, color = Lemon)
}

/** İki ucu sivri yaprak; [width] en geniş yerdeki kalınlıktır. */
private fun DrawScope.drawLeaf(center: Offset, angle: Float, length: Float, width: Float, color: Color) {
    val half = length / 2
    val path = Path().apply {
        moveTo(center.x - half, center.y)
        quadraticTo(center.x, center.y - width, center.x + half, center.y)
        quadraticTo(center.x, center.y + width, center.x - half, center.y)
        close()
    }
    rotate(degrees = angle, pivot = center) {
        drawPath(path = path, color = color)
    }
}
