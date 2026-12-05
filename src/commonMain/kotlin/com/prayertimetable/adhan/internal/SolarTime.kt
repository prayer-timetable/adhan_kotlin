package com.prayertimetable.adhan.internal

import com.prayertimetable.adhan.Coordinates
import kotlinx.datetime.LocalDate
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.tan

/**
 * Solar transit, sunrise and sunset for one civil day at one location.
 * Times are **decimal hours in UTC** when they exist; see [hasSunriseAndSunset].
 */
internal class SolarTime(date: LocalDate, val observer: Coordinates) {

    val solar: SolarCoordinates
    val prevSolar: SolarCoordinates
    val nextSolar: SolarCoordinates

    val approxTransit: Double
    val transit: Double
    val sunrise: Double
    val sunset: Double

    /**
     * Whether the sun rises and sets on this day. When it does not (a polar
     * day or night), [sunrise] and [sunset] are not real times.
     */
    val hasSunriseAndSunset: Boolean

    init {
        val julianDay = Astronomical.julianDay(date.year, date.month.ordinal + 1, date.day, 0.0)

        solar = SolarCoordinates(julianDay)
        prevSolar = SolarCoordinates(julianDay - 1)
        nextSolar = SolarCoordinates(julianDay + 1)

        val m0 = Astronomical.approximateTransit(
            observer.longitude,
            solar.apparentSiderealTime,
            solar.rightAscension,
        )
        val solarAltitude = -50.0 / 60.0

        approxTransit = m0

        hasSunriseAndSunset =
            Astronomical.hourAngleExists(solarAltitude, observer, solar.declination)

        transit = Astronomical.correctedTransit(
            m0,
            observer.longitude,
            solar.apparentSiderealTime,
            solar.rightAscension,
            prevSolar.rightAscension,
            nextSolar.rightAscension,
        )

        sunrise = Astronomical.correctedHourAngle(
            m0,
            solarAltitude,
            observer,
            false,
            solar.apparentSiderealTime,
            solar.rightAscension,
            prevSolar.rightAscension,
            nextSolar.rightAscension,
            solar.declination,
            prevSolar.declination,
            nextSolar.declination,
        )

        sunset = Astronomical.correctedHourAngle(
            m0,
            solarAltitude,
            observer,
            true,
            solar.apparentSiderealTime,
            solar.rightAscension,
            prevSolar.rightAscension,
            nextSolar.rightAscension,
            solar.declination,
            prevSolar.declination,
            nextSolar.declination,
        )
    }

    fun hourAngle(angle: Double, afterTransit: Boolean): Double =
        Astronomical.correctedHourAngle(
            approxTransit,
            angle,
            observer,
            afterTransit,
            solar.apparentSiderealTime,
            solar.rightAscension,
            prevSolar.rightAscension,
            nextSolar.rightAscension,
            solar.declination,
            prevSolar.declination,
            nextSolar.declination,
        )

    /**
     * Shadow angle calculation for Asr prayer. When the shadow of an object
     * equals [shadowLength] times its height (plus the shadow at solar noon),
     * Asr begins. Equations from Astronomical Algorithms page 105.
     */
    fun afternoon(shadowLength: Double): Double {
        val tangent = abs(observer.latitude - solar.declination)
        val inverse = shadowLength + tan(degreesToRadians(tangent))
        val angle = radiansToDegrees(atan(1.0 / inverse))
        return hourAngle(angle, true)
    }
}
