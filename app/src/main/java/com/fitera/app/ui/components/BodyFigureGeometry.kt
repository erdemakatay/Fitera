package com.fitera.app.ui.components

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

internal const val BodyFigureRows = 108
internal const val BodyFigureColumnPitch = 0.0104f
internal const val BodyFigureHalfColumns = 26

private const val Columns = BodyFigureHalfColumns * 2 + 1
private const val Cells = BodyFigureRows * Columns

private const val MinPartWidth = 0.0015f

private const val BlendSharpness = 150f
private const val BlendOffset = 0.05f

private val KeyLight = unitVector(-0.92f, -0.3f, 0.36f)
private val RimLight = unitVector(0.95f, -0.25f, 0.1f)
private const val LightWrap = 0.03f
private const val VerticalRelief = 0.45f
private const val AmbientLight = 0.05f
private const val KeyGain = 1.18f
private const val KeyExponent = 1.1f
private const val RimExponent = 1.35f

private val FemaleOutline = BodyOutline(
    widths = mapOf(
        BodyPart.HAIR to curve(
            -.006f, 0f,  .002f, .02f,  .02f, .04f,  .05f, .0505f,  .085f, .0535f,  .12f, .055f,  .145f, .053f,
            .162f, .045f,  .174f, .026f,  .179f, 0f,
        ),
        BodyPart.TORSO to curve(
            .146f, 0f,  .154f, .026f,  .163f, .055f,  .174f, .081f,  .188f, .0965f,  .208f, .0995f,
            .24f, .0925f,  .27f, .0905f,  .295f, .0865f,  .325f, .0785f,  .355f, .0725f,  .385f, .0697f,
            .41f, .0712f,  .44f, .0785f,  .47f, .0885f,  .5f, .0965f,  .53f, .0995f,  .56f, .0995f,
        ),
        BodyPart.NECK to curve(
            .1f, .0185f,  .13f, .0185f,  .148f, .021f,  .163f, .03f,  .176f, 0f,
        ),
        BodyPart.LEG to curve(
            .45f, .041f,  .5f, .047f,  .54f, .0488f,  .57f, .0482f,  .62f, .0452f,  .68f, .0385f,  .715f, .0325f,
            .742f, .0305f,  .785f, .0325f,  .815f, .0325f,  .87f, .0255f,  .92f, .0178f,  .948f, .0155f,
            .968f, .0185f,  .988f, .0235f,  1f, .0225f,
        ),
        BodyPart.ARM to curve(
            .183f, 0f,  .19f, .0125f,  .204f, .0208f,  .23f, .0245f,  .27f, .0228f,  .32f, .0205f,
            .365f, .0182f,  .395f, .0188f,  .425f, .0178f,  .465f, .0138f,  .49f, .0116f,  .508f, .0132f,
            .53f, .0152f,  .55f, .0128f,  .567f, .007f,  .572f, 0f,
        ),
        BodyPart.HEAD to curve(
            .004f, 0f,  .012f, .019f,  .03f, .034f,  .055f, .0395f,  .08f, .0385f,  .1f, .0325f,  .117f, .0215f,
            .129f, .009f,  .133f, 0f,
        ),
        BodyPart.FRINGE to curve(
            -.006f, 0f,  .002f, .02f,  .016f, .036f,  .028f, .034f,  .038f, 0f,
        ),
    ),
    armAxis = curve(
        .18f, .0815f,  .2f, .0975f,  .225f, .1055f,  .25f, .1105f,  .3f, .1165f,  .36f, .1235f,  .42f, .1335f,
        .48f, .1435f,  .52f, .1485f,  .57f, .15f,
    ),
    legAxis = curve(
        .46f, .0475f,  .5f, .0495f,  .56f, .052f,  .62f, .0522f,  .7f, .0495f,  .76f, .0475f,  .82f, .0475f,
        .9f, .0455f,  .95f, .0445f,  .98f, .049f,  1f, .052f,
    ),
    growth = mapOf(
        BodyPart.HAIR to curve(
            0f, .05f,  .18f, .1f,
        ),
        BodyPart.TORSO to curve(
            .146f, .2f,  .175f, .2f,  .21f, .24f,  .26f, .42f,  .31f, .72f,  .36f, 1.02f,  .4f, 1.16f,
            .44f, 1.05f,  .48f, .88f,  .53f, .78f,  .56f, .78f,
        ),
        BodyPart.NECK to curve(
            .1f, .5f,  .148f, .6f,  .176f, .35f,
        ),
        BodyPart.LEG to curve(
            .45f, .95f,  .49f, .88f,  .54f, .83f,  .62f, .77f,  .7f, .61f,  .742f, .54f,  .8f, .57f,  .87f, .45f,
            .93f, .3f,  .97f, .12f,  1f, .05f,
        ),
        BodyPart.ARM to curve(
            .183f, .45f,  .23f, .95f,  .3f, .95f,  .365f, .7f,  .42f, .55f,  .465f, .4f,  .508f, .16f,
            .572f, .1f,
        ),
        BodyPart.HEAD to curve(
            0f, .06f,  .06f, .1f,  .1f, .3f,  .133f, .45f,
        ),
        BodyPart.FRINGE to curve(
            0f, .05f,  .04f, .05f,
        ),
    ),
    armAxisGrowth = curve(
        .18f, .012f,  .21f, .022f,  .26f, .036f,  .32f, .052f,  .4f, .066f,  .48f, .072f,  .57f, .07f,
    ),
    legAxisGrowth = curve(
        .45f, .042f,  .5f, .042f,  .54f, .041f,  .62f, .036f,  .7f, .026f,  .8f, .019f,  .9f, .014f,  1f, .012f,
    ),
)

private val MaleOutline = BodyOutline(
    widths = mapOf(
        BodyPart.HAIR to curve(
            -.004f, 0f,  .004f, .021f,  .02f, .037f,  .04f, .0445f,  .058f, .0452f,  .07f, .044f,  .078f, 0f,
        ),
        BodyPart.TORSO to curve(
            .136f, 0f,  .145f, .036f,  .156f, .068f,  .168f, .0965f,  .182f, .1165f,  .2f, .1245f,  .23f, .121f,
            .265f, .113f,  .3f, .1035f,  .34f, .0935f,  .38f, .0855f,  .415f, .0828f,  .45f, .0848f,
            .485f, .0892f,  .52f, .0922f,  .56f, .0935f,
        ),
        BodyPart.NECK to curve(
            .1f, .0275f,  .13f, .028f,  .146f, .0315f,  .16f, .044f,  .174f, 0f,
        ),
        BodyPart.LEG to curve(
            .45f, .038f,  .5f, .0435f,  .54f, .0462f,  .57f, .0468f,  .62f, .0458f,  .68f, .0405f,
            .715f, .0352f,  .742f, .0335f,  .785f, .0368f,  .815f, .0368f,  .87f, .0298f,  .92f, .0212f,
            .948f, .0186f,  .968f, .0222f,  .988f, .0285f,  1f, .0275f,
        ),
        BodyPart.ARM to curve(
            .18f, 0f,  .187f, .0165f,  .202f, .0285f,  .226f, .0345f,  .265f, .0325f,  .31f, .0295f,
            .36f, .0245f,  .39f, .0258f,  .42f, .0248f,  .462f, .0188f,  .49f, .0152f,  .508f, .0172f,
            .53f, .0195f,  .553f, .0165f,  .572f, .009f,  .578f, 0f,
        ),
        BodyPart.HEAD to curve(
            .002f, 0f,  .012f, .0225f,  .03f, .0375f,  .055f, .0428f,  .08f, .0425f,  .1f, .038f,  .118f, .028f,
            .131f, .014f,  .137f, 0f,
        ),
        BodyPart.FRINGE to curve(
            -.004f, 0f,  .004f, .021f,  .016f, .034f,  .026f, .034f,  .035f, 0f,
        ),
    ),
    armAxis = curve(
        .176f, .102f,  .198f, .1225f,  .225f, .1325f,  .25f, .1378f,  .3f, .1445f,  .36f, .1525f,  .42f, .1625f,
        .48f, .1725f,  .52f, .1765f,  .57f, .1775f,
    ),
    legAxis = curve(
        .46f, .0435f,  .5f, .0455f,  .56f, .0492f,  .62f, .054f,  .7f, .0565f,  .76f, .058f,  .82f, .0595f,
        .9f, .06f,  .95f, .06f,  .98f, .0655f,  1f, .0695f,
    ),
    growth = mapOf(
        BodyPart.HAIR to curve(
            0f, .05f,  .08f, .06f,
        ),
        BodyPart.TORSO to curve(
            .136f, .15f,  .17f, .14f,  .2f, .17f,  .25f, .33f,  .3f, .62f,  .35f, .92f,  .395f, 1.08f,
            .43f, 1.04f,  .47f, .9f,  .52f, .78f,  .56f, .72f,
        ),
        BodyPart.NECK to curve(
            .1f, .4f,  .146f, .45f,  .174f, .25f,
        ),
        BodyPart.LEG to curve(
            .45f, 1.02f,  .48f, .92f,  .54f, .76f,  .62f, .64f,  .7f, .47f,  .742f, .41f,  .8f, .43f,
            .87f, .35f,  .93f, .24f,  .97f, .1f,  1f, .05f,
        ),
        BodyPart.ARM to curve(
            .18f, .35f,  .23f, .68f,  .3f, .66f,  .36f, .55f,  .42f, .42f,  .465f, .32f,  .508f, .14f,
            .572f, .1f,
        ),
        BodyPart.HEAD to curve(
            0f, .05f,  .06f, .1f,  .1f, .3f,  .137f, .5f,
        ),
        BodyPart.FRINGE to curve(
            0f, .05f,  .04f, .05f,
        ),
    ),
    armAxisGrowth = curve(
        .176f, .01f,  .21f, .018f,  .26f, .03f,  .32f, .045f,  .4f, .062f,  .48f, .07f,  .57f, .068f,
    ),
    legAxisGrowth = curve(
        .45f, .043f,  .49f, .041f,  .54f, .037f,  .62f, .029f,  .7f, .02f,  .8f, .014f,  .9f, .01f,  1f, .008f,
    ),
)

private val Parts = BodyPart.entries.toTypedArray()
private val Female = SampledOutline(FemaleOutline)
private val Male = SampledOutline(MaleOutline)

private enum class BodyPart(val depth: Float, val bulge: Float, val tone: Float) {
    HAIR(-0.004f, 0.75f, 0.5f),
    TORSO(0f, 0.6f, 1f),
    NECK(0.012f, 0.7f, 1f),
    LEG(0.002f, 0.95f, 1f),
    ARM(0.004f, 1f, 1f),
    HEAD(0.03f, 0.95f, 1f),
    FRINGE(0.05f, 0.8f, 0.5f),
}

internal enum class BodyAxis { ARM, LEG }

private class BodyOutline(
    val widths: Map<BodyPart, MonotoneCurve>,
    val armAxis: MonotoneCurve,
    val legAxis: MonotoneCurve,
    val growth: Map<BodyPart, MonotoneCurve>,
    val armAxisGrowth: MonotoneCurve,
    val legAxisGrowth: MonotoneCurve,
)

private fun curve(vararg points: Float) = MonotoneCurve(points)

private fun unitVector(x: Float, y: Float, z: Float): FloatArray {
    val length = sqrt(x * x + y * y + z * z)
    return floatArrayOf(x / length, y / length, z / length)
}

private class SampledOutline(outline: BodyOutline) {
    val widths = BodyPart.entries.map { sample(outline.widths.getValue(it), keepEnds = false) }
    val growth = BodyPart.entries.map { sample(outline.growth.getValue(it), keepEnds = true) }
    val armAxis = sample(outline.armAxis, keepEnds = true)
    val legAxis = sample(outline.legAxis, keepEnds = true)
    val armAxisGrowth = sample(outline.armAxisGrowth, keepEnds = true)
    val legAxisGrowth = sample(outline.legAxisGrowth, keepEnds = true)

    private fun sample(curve: MonotoneCurve, keepEnds: Boolean) =
        FloatArray(BodyFigureRows) { row -> curve.at(rowY(row), keepEnds) }
}

internal class MonotoneCurve(private val points: FloatArray) {
    private val count = points.size / 2
    private val tangents = FloatArray(count)

    init {
        val slopes = FloatArray(count - 1) { (y(it + 1) - y(it)) / (x(it + 1) - x(it)) }
        tangents[0] = slopes.first()
        tangents[count - 1] = slopes.last()
        for (i in 1 until count - 1) {
            tangents[i] = if (slopes[i - 1] * slopes[i] <= 0f) 0f else (slopes[i - 1] + slopes[i]) / 2f
        }
        for (i in slopes.indices) {
            val slope = slopes[i]
            if (slope == 0f) {
                tangents[i] = 0f
                tangents[i + 1] = 0f
                continue
            }
            val a = tangents[i] / slope
            val b = tangents[i + 1] / slope
            val length = a * a + b * b
            if (length > 9f) {
                val scale = 3f / sqrt(length)
                tangents[i] = scale * a * slope
                tangents[i + 1] = scale * b * slope
            }
        }
    }

    fun at(x: Float, keepEnds: Boolean = false): Float {
        if (x < x(0)) return if (keepEnds) y(0) else 0f
        if (x > x(count - 1)) return if (keepEnds) y(count - 1) else 0f
        var i = 0
        while (i < count - 2 && x > x(i + 1)) i++
        val span = x(i + 1) - x(i)
        val t = (x - x(i)) / span
        val t2 = t * t
        val t3 = t2 * t
        return (2 * t3 - 3 * t2 + 1) * y(i) + (t3 - 2 * t2 + t) * span * tangents[i] +
            (3 * t2 - 2 * t3) * y(i + 1) + (t3 - t2) * span * tangents[i + 1]
    }

    private fun x(i: Int) = points[2 * i]
    private fun y(i: Int) = points[2 * i + 1]
}

internal fun bodyAxisX(axis: BodyAxis, y: Float, maleness: Float): Float {
    val row = (y * BodyFigureRows).toInt().coerceIn(0, BodyFigureRows - 1)
    return when (axis) {
        BodyAxis.ARM -> mix(Female.armAxis[row], Male.armAxis[row], maleness)
        BodyAxis.LEG -> mix(Female.legAxis[row], Male.legAxis[row], maleness)
    }
}

internal class BodyFigureGeometry {
    val dotX = FloatArray(Cells)
    val dotY = FloatArray(Cells)

    val dotSize = FloatArray(Cells)

    val dotAccent = FloatArray(Cells)

    val dotCell = IntArray(Cells)

    var dotCount = 0
        private set

    private val surface = FloatArray(Cells)
    private val smoothSurface = FloatArray(Cells)
    private val coverage = FloatArray(Cells)
    private val tone = FloatArray(Cells)

    private val normalX = FloatArray(Cells)
    private val normalY = FloatArray(Cells)
    private val normalZ = FloatArray(Cells)
    private val dotTone = FloatArray(Cells)
    private val dotCoverage = FloatArray(Cells)

    private val rowWidths = FloatArray(BodyPart.entries.size)

    fun shape(maleness: Float, mass: Float) = build(mass) { maleness }

    fun shapeSweep(from: Float, to: Float, front: Float, mass: Float) =
        build(mass) { y -> mix(from, to, smoothStep((front - y) / 0.1f + 0.4f)) }

    private inline fun build(mass: Float, malenessAt: (Float) -> Float) {
        for (row in 0 until BodyFigureRows) buildRow(row, malenessAt(rowY(row)), mass)
        smoothSurface()
        collectDots()
    }

    private fun buildRow(row: Int, maleness: Float, mass: Float) {
        val y = rowY(row)
        for (part in rowWidths.indices) {
            val growth = mix(Female.growth[part][row], Male.growth[part][row], maleness)
            rowWidths[part] = mix(Female.widths[part][row], Male.widths[part][row], maleness) * (1f + mass * growth)
        }
        val armAxis = mix(Female.armAxis[row], Male.armAxis[row], maleness) +
            mass * mix(Female.armAxisGrowth[row], Male.armAxisGrowth[row], maleness)
        val legAxis = mix(Female.legAxis[row], Male.legAxis[row], maleness) +
            mass * mix(Female.legAxisGrowth[row], Male.legAxisGrowth[row], maleness)
        val torso = BodyPart.TORSO.ordinal
        val torsoGrowth = 1f + mass * mix(Female.growth[torso][row], Male.growth[torso][row], maleness)
        val torsoFlatness = 1f - 0.34f * smoothStep((y - 0.45f) / 0.1f)

        for (column in 0 until Columns) {
            val x = columnX(row, column)
            val legShare = smoothStep((y - (0.55f - 0.95f * abs(x) / torsoGrowth)) / 0.03f + 0.5f)
            var trunk = 0f
            var sum = 0f
            var top = -1f
            var cellCoverage = 0f
            var cellTone = 1f
            for (part in Parts) {
                val width = rowWidths[part.ordinal]
                if (width < MinPartWidth) continue
                val distance = when (part) {
                    BodyPart.ARM -> abs(abs(x) - armAxis)
                    BodyPart.LEG -> abs(abs(x) - legAxis)
                    else -> abs(x)
                }
                if (distance >= width) continue
                val share = when (part) {
                    BodyPart.TORSO -> 1f - legShare
                    BodyPart.LEG -> legShare
                    else -> 1f
                }
                if (share < 0.02f) continue
                val height = part.depth + part.bulge * sqrt(width * width - distance * distance)
                when (part) {
                    BodyPart.TORSO -> trunk += share * height * torsoFlatness
                    BodyPart.LEG -> trunk += share * height
                    else -> sum += blendWeight(height)
                }
                cellCoverage = max(cellCoverage, (width - distance) / BodyFigureColumnPitch)
                if (height > top) {
                    top = height
                    cellTone = part.tone
                }
            }
            if (trunk != 0f) sum += blendWeight(trunk)
            val cell = row * Columns + column
            coverage[cell] = cellCoverage
            tone[cell] = cellTone
            surface[cell] = if (cellCoverage > 0f) ln(sum) / BlendSharpness + BlendOffset else 0f
        }
    }

    private fun smoothSurface() {
        forEachCell { row, column, cell ->
            if (coverage[cell] == 0f) {
                smoothSurface[cell] = 0f
                return@forEachCell
            }
            var sum = surface[cell] * 2f
            var weight = 2f
            val shift = row and 1
            forEachNeighbour(row, column, shift) { neighbour ->
                if (coverage[neighbour] > 0f) {
                    sum += surface[neighbour]
                    weight += 1f
                }
            }
            smoothSurface[cell] = sum / weight
        }
    }

    private fun collectDots() {
        var count = 0
        forEachCell { row, column, cell ->
            if (coverage[cell] == 0f) return@forEachCell
            val shift = row and 1
            val slopeX = (heightAt(row, column + 1) - heightAt(row, column - 1)) / (2f * BodyFigureColumnPitch)
            val below = heightAt(row + 1, column + shift - 1) + heightAt(row + 1, column + shift)
            val above = heightAt(row - 1, column + shift - 1) + heightAt(row - 1, column + shift)
            val slopeY = (below - above) * BodyFigureRows / 4f * VerticalRelief
            val length = sqrt(1f + slopeX * slopeX + slopeY * slopeY)
            dotX[count] = columnX(row, column)
            dotY[count] = rowY(row)
            dotCell[count] = cell
            normalX[count] = -slopeX / length
            normalY[count] = -slopeY / length
            normalZ[count] = 1f / length
            dotTone[count] = tone[cell]
            dotCoverage[count] = min(1f, 0.35f + 0.65f * coverage[cell])
            count++
        }
        dotCount = count
    }

    fun light(sway: Float = 0f) {
        val keyX = KeyLight[0] + sway
        for (i in 0 until dotCount) {
            val nx = normalX[i]
            val ny = normalY[i]
            val nz = normalZ[i]
            val keyDot = (nx * keyX + ny * KeyLight[1] + nz * KeyLight[2] + LightWrap) / (1f + LightWrap)
            val rimDot = nx * RimLight[0] + ny * RimLight[1] + nz * RimLight[2]
            val key = if (keyDot > 0f) keyDot.pow(KeyExponent) else 0f
            val rim = if (rimDot > 0f) rimDot.pow(RimExponent) else 0f
            val lit = (AmbientLight + KeyGain * key) * dotTone[i]
            val edge = rim * if (dotTone[i] < 1f) 0.8f else 1f
            dotSize[i] = min(1f, lit + edge) * dotCoverage[i]
            dotAccent[i] = edge / (lit + edge + 0.001f) * min(1f, rim * 2.2f)
        }
    }

    private fun heightAt(row: Int, column: Int): Float =
        if (row in 0 until BodyFigureRows && column in 0 until Columns) smoothSurface[row * Columns + column] else 0f

    private inline fun forEachCell(action: (row: Int, column: Int, cell: Int) -> Unit) {
        for (row in 0 until BodyFigureRows) {
            for (column in 0 until Columns) action(row, column, row * Columns + column)
        }
    }

    private inline fun forEachNeighbour(row: Int, column: Int, shift: Int, action: (cell: Int) -> Unit) {
        for (rowStep in -1..1) {
            val neighbourRow = row + rowStep
            if (neighbourRow !in 0 until BodyFigureRows) continue
            val first = if (rowStep == 0) column - 1 else column + shift - 1
            val second = if (rowStep == 0) column + 1 else column + shift
            if (first in 0 until Columns) action(neighbourRow * Columns + first)
            if (second in 0 until Columns) action(neighbourRow * Columns + second)
        }
    }
}

private fun rowY(row: Int): Float = (row + 0.5f) / BodyFigureRows

private fun columnX(row: Int, column: Int): Float =
    (column - BodyFigureHalfColumns + if (row and 1 == 1) 0.5f else 0f) * BodyFigureColumnPitch

private fun blendWeight(height: Float): Float = exp((height - BlendOffset) * BlendSharpness)

internal fun mix(from: Float, to: Float, share: Float): Float = from + (to - from) * share

internal fun smoothStep(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}
