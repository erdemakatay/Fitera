package com.fitera.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

private const val ROBOT_UNITS_W = 141f
private const val AVATAR_UNITS_W = 16f

// 1 birim ≈ 1,184 dp (görselde telefon iç genişliği ≈ 332 px ≈ 393 dp)
private val RobotWidth = 167.dp
private val RobotHeight = 225.dp
private val AvatarWidth = 19.dp
private val AvatarHeight = 17.dp

// Görselden örneklenen illüstrasyon renkleri
private val RobotCream = Color(0xFFEDE6D6)
private val RobotCreamShade = Color(0xFFDFD8C9)
private val RobotAccent = Color(0xFFD9C49E)
private val RobotEye = Color(0xFFE3CDA5)
private val RobotEyeHighlight = Color(0xFFF6EFDF)
private val RobotVisor = Color(0xFF0B0B0B)
private val RobotBody = Color(0xFF1F1E1C)
private val RobotLimb = Color(0xFF2A2826)
private val RobotAntennaStem = Color(0xFF8F8D88)
private val RobotHeart = Color(0xFF4CC38A)

@Composable
fun CoachRobot(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(RobotWidth, RobotHeight)) {
        scale(scale = size.width / ROBOT_UNITS_W, pivot = Offset.Zero) {
            drawRobot()
        }
    }
}

@Composable
fun CoachAvatar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(AvatarWidth, AvatarHeight)) {
        scale(scale = size.width / AVATAR_UNITS_W, pivot = Offset.Zero) {
            roundRect(RobotCream, 0f, 0f, 16f, 14.5f, 5f)
            roundRect(RobotVisor, 2.5f, 4f, 13.5f, 10.5f, 3.25f)
            roundRect(RobotCream, 5.5f, 5.75f, 7.5f, 8.75f, 1f)
            roundRect(RobotCream, 8.5f, 5.75f, 10.5f, 8.75f, 1f)
        }
    }
}

private fun DrawScope.drawRobot() {

    drawLine(RobotAntennaStem, Offset(70.5f, 14f), Offset(70.5f, 30f), strokeWidth = 1.5f)
    drawPath(
        Path().apply {
            moveTo(70.5f, 3.5f)
            lineTo(77f, 10.5f)
            lineTo(70.5f, 17.5f)
            lineTo(64f, 10.5f)
            close()
        },
        RobotAccent,
    )

    drawArc(
        color = RobotAccent,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(21f, 23.5f),
        size = Size(99f, 91f),
        style = Stroke(width = 3f),
    )

    val armStroke = Stroke(width = 11f, cap = StrokeCap.Round)
    drawPath(
        Path().apply {
            moveTo(35f, 142f)
            quadraticTo(17f, 149f, 15.5f, 179f)
        },
        RobotLimb,
        style = armStroke,
    )
    drawPath(
        Path().apply {
            moveTo(106f, 142f)
            quadraticTo(133f, 132f, 133f, 90f)
        },
        RobotLimb,
        style = armStroke,
    )

    drawRect(RobotLimb, Offset(61.75f, 108f), Size(17.5f, 12f))
    roundRect(RobotBody, 30.5f, 119f, 109f, 185f, 17f)
    drawRoundRect(
        color = RobotLimb,
        topLeft = Offset(30.5f, 119f),
        size = Size(78.5f, 66f),
        cornerRadius = CornerRadius(17f),
        style = Stroke(width = 1f),
    )

    drawPath(heartPath(left = 46f, top = 133f), RobotHeart)
    roundRect(RobotVisor, 55.5f, 148f, 85.5f, 150f, 1f) // bar
    roundRect(RobotVisor, 58f, 144f, 61.5f, 154f, 1f)
    roundRect(RobotVisor, 79.5f, 144f, 83f, 154f, 1f)
    roundRect(RobotVisor, 55f, 146f, 57.5f, 152f, 1f)
    roundRect(RobotVisor, 83.5f, 146f, 86f, 152f, 1f)

    roundRect(RobotAccent, 14f, 55f, 28f, 83f, 6f)
    roundRect(RobotAccent, 113f, 55f, 127f, 83f, 6f)

    drawRoundRect(
        brush = Brush.verticalGradient(
            0f to RobotCream,
            0.72f to RobotCream,
            0.75f to RobotCreamShade,
            1f to RobotCreamShade,
            startY = 30f,
            endY = 111f,
        ),
        topLeft = Offset(24f, 30f),
        size = Size(93f, 81f),
        cornerRadius = CornerRadius(26f),
    )

    // Yüz paneli, gözler, gülümseme
    roundRect(RobotVisor, 37f, 51f, 104f, 89f, 19f)
    roundRect(RobotEye, 51.9f, 61f, 62.9f, 76.5f, 5.5f)
    roundRect(RobotEye, 78.1f, 61f, 89.1f, 76.5f, 5.5f)
    drawCircle(RobotEyeHighlight, radius = 1.8f, center = Offset(55.4f, 64.6f))
    drawCircle(RobotEyeHighlight, radius = 1.8f, center = Offset(81.6f, 64.6f))
    drawArc(
        color = RobotAccent,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(63f, 74f),
        size = Size(15f, 8f),
        style = Stroke(width = 2f, cap = StrokeCap.Round),
    )

    // Mikrofon
    drawPath(
        Path().apply {
            moveTo(119f, 82f)
            quadraticTo(115f, 98f, 93f, 101.5f)
        },
        RobotBody,
        style = Stroke(width = 2f, cap = StrokeCap.Round),
    )
    drawCircle(RobotBody, radius = 3.5f, center = Offset(93f, 101.5f))

    // Eller
    drawCircle(RobotCream, radius = 8f, center = Offset(15.5f, 179f))
    drawCircle(RobotCream, radius = 8f, center = Offset(133f, 90f))
}

/** 48 × 38,5 birimlik kalp; sol üst köşesi (left, top). */
private fun heartPath(left: Float, top: Float) = Path().apply {
    moveTo(24f, 38.5f)
    cubicTo(24f, 38.5f, 0f, 24f, 0f, 11f)
    cubicTo(0f, 4f, 5f, 0f, 12f, 0f)
    cubicTo(17.5f, 0f, 21.5f, 3f, 24f, 6.5f)
    cubicTo(26.5f, 3f, 30.5f, 0f, 36f, 0f)
    cubicTo(43f, 0f, 48f, 4f, 48f, 11f)
    cubicTo(48f, 24f, 24f, 38.5f, 24f, 38.5f)
    close()
    translate(Offset(left, top))
}

private fun DrawScope.roundRect(
    color: Color,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    radius: Float,
) = drawRoundRect(
    color = color,
    topLeft = Offset(left, top),
    size = Size(right - left, bottom - top),
    cornerRadius = CornerRadius(radius),
)
