package com.prayertimetable.adhan.internal

import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.floor

internal fun degreesToRadians(degrees: Double): Double = (degrees * PI) / 180.0

internal fun radiansToDegrees(radians: Double): Double = (radians * 180.0) / PI

/** `number - max * floor(number / max)` — Dart's `normalizeToScale`. */
internal fun normalizeToScale(number: Double, max: Double): Double =
    number - (max * floor(number / max))

internal fun unwindAngle(angle: Double): Double = normalizeToScale(angle, 360.0)

internal fun quadrantShiftAngle(angle: Double): Double =
    if (angle >= -180 && angle <= 180) {
        angle
    } else {
        angle - (360 * dartRound(angle / 360))
    }

/**
 * Dart's `double.round()`: rounds half **away from zero** and returns an `Int`.
 *
 * `kotlin.math.round` rounds half to even, which would drift the computed
 * times by a second on exact `.5` boundaries and break parity with adhan_dart.
 */
internal fun dartRound(value: Double): Int =
    if (value >= 0) {
        floor(value + 0.5).toInt()
    } else {
        ceil(value - 0.5).toInt()
    }
