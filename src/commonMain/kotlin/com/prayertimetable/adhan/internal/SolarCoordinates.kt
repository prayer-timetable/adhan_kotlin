package com.prayertimetable.adhan.internal

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

internal class SolarCoordinates(julianDay: Double) {

    val declination: Double
    val rightAscension: Double
    val apparentSiderealTime: Double

    init {
        val t = Astronomical.julianCentury(julianDay)
        val l0 = Astronomical.meanSolarLongitude(t)
        val lp = Astronomical.meanLunarLongitude(t)
        val omega = Astronomical.ascendingLunarNodeLongitude(t)
        val lambda = degreesToRadians(Astronomical.apparentSolarLongitude(t, l0))
        val theta0 = Astronomical.meanSiderealTime(t)
        val dPsi = Astronomical.nutationInLongitude(t, l0, lp, omega)
        val dEpsilon = Astronomical.nutationInObliquity(t, l0, lp, omega)
        val epsilon0 = Astronomical.meanObliquityOfTheEcliptic(t)
        val epsilonApparent =
            degreesToRadians(Astronomical.apparentObliquityOfTheEcliptic(t, epsilon0))

        /* Declination: the angle between the Sun's rays and the Earth's equator.
           Equation from Astronomical Algorithms page 165 */
        declination = radiansToDegrees(asin(sin(epsilonApparent) * sin(lambda)))

        /* Right ascension: angular distance on the celestial equator from the
           vernal equinox to the hour circle.
           Equation from Astronomical Algorithms page 165 */
        rightAscension = unwindAngle(
            radiansToDegrees(atan2(cos(epsilonApparent) * sin(lambda), cos(lambda))),
        )

        /* Apparent sidereal time: the hour angle of the vernal equinox.
           Equation from Astronomical Algorithms page 88 */
        apparentSiderealTime = theta0 +
            (((dPsi * 3600) * cos(degreesToRadians(epsilon0 + dEpsilon))) / 3600)
    }
}
