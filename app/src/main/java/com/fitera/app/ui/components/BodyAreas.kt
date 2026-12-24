package com.fitera.app.ui.components

import com.fitera.app.data.model.BodyArea
import kotlin.math.abs
import kotlin.math.hypot

private const val TouchReach = 0.085f

internal class BodySpot(
    private val axis: BodyAxis?,
    private val offsetX: Float,
    val y: Float,
    val radius: Float,
) {
    fun x(maleness: Float): Float = if (axis == null) offsetX else bodyAxisX(axis, y, maleness)
}

private val ShoulderSpot = BodySpot(BodyAxis.ARM, offsetX = 0f, y = 0.212f, radius = 0.042f)
private val LowerBackSpot = BodySpot(axis = null, offsetX = 0f, y = 0.402f, radius = 0.052f)
private val KneeSpot = BodySpot(BodyAxis.LEG, offsetX = 0f, y = 0.738f, radius = 0.04f)
private val NeckSpot = BodySpot(axis = null, offsetX = 0f, y = 0.15f, radius = 0.034f)
private val ElbowSpot = BodySpot(BodyAxis.ARM, offsetX = 0f, y = 0.378f, radius = 0.032f)
private val WristSpot = BodySpot(BodyAxis.ARM, offsetX = 0f, y = 0.492f, radius = 0.026f)
private val HipSpot = BodySpot(axis = null, offsetX = 0.066f, y = 0.5f, radius = 0.04f)

internal val BodyArea.spot: BodySpot
    get() = when (this) {
        BodyArea.SHOULDER -> ShoulderSpot
        BodyArea.LOWER_BACK -> LowerBackSpot
        BodyArea.KNEE -> KneeSpot
        BodyArea.NECK -> NeckSpot
        BodyArea.ELBOW -> ElbowSpot
        BodyArea.WRIST -> WristSpot
        BodyArea.HIP -> HipSpot
    }

internal fun bodyAreaAt(x: Float, y: Float, maleness: Float): BodyArea? =
    BodyArea.entries
        .map { area -> area to hypot(abs(x) - area.spot.x(maleness), y - area.spot.y) }
        .filter { (_, distance) -> distance < TouchReach }
        .minByOrNull { (_, distance) -> distance }
        ?.first
