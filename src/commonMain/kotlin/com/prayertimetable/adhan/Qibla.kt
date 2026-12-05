package com.prayertimetable.adhan

import com.prayertimetable.adhan.internal.degreesToRadians
import com.prayertimetable.adhan.internal.radiansToDegrees
import com.prayertimetable.adhan.internal.unwindAngle
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * Qibla (direction to the Kaaba) from a set of coordinates.
 *
 * ```kotlin
 * val degrees = Qibla.qibla(Coordinates(-39.231, 12.412)) // ~28.02
 * ```
 */
public object Qibla {

    /** Coordinates of the Kaaba in Makkah. */
    public val MAKKAH: Coordinates = Coordinates(21.4225241, 39.8261818)

    /**
     * Direction of the Qibla from [coordinates], in degrees clockwise from
     * true north (0–360).
     *
     * Equation from *Spherical Trigonometry for the use of colleges and
     * schools*, page 50.
     */
    public fun qibla(coordinates: Coordinates): Double {
        val term1 = sin(degreesToRadians(MAKKAH.longitude) - degreesToRadians(coordinates.longitude))
        val term2 = cos(degreesToRadians(coordinates.latitude)) *
            tan(degreesToRadians(MAKKAH.latitude))
        val term3 = sin(degreesToRadians(coordinates.latitude)) *
            cos(degreesToRadians(MAKKAH.longitude) - degreesToRadians(coordinates.longitude))
        val angle = atan2(term1, term2 - term3)
        return unwindAngle(radiansToDegrees(angle))
    }
}
