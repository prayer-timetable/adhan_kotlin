package com.prayertimetable.adhan.internal

import com.prayertimetable.adhan.Coordinates
import com.prayertimetable.adhan.Shafaq
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan
import kotlin.time.Instant

/**
 * High precision astronomical equations from Jean Meeus,
 * *Astronomical Algorithms* — a direct port of `adhan_dart`'s
 * `Astronomical.dart`.
 */
internal object Astronomical {

    /* The geometric mean longitude of the sun in degrees. */
    fun meanSolarLongitude(julianCentury: Double): Double {
        val t = julianCentury
        /* Equation from Astronomical Algorithms page 163 */
        val term1 = 280.4664567
        val term2 = 36000.76983 * t
        val term3 = 0.0003032 * t * t
        val l0 = term1 + term2 + term3
        return unwindAngle(l0)
    }

    /* The geometric mean longitude of the moon in degrees. */
    fun meanLunarLongitude(julianCentury: Double): Double {
        val t = julianCentury
        /* Equation from Astronomical Algorithms page 144 */
        val term1 = 218.3165
        val term2 = 481267.8813 * t
        val lp = term1 + term2
        return unwindAngle(lp)
    }

    fun ascendingLunarNodeLongitude(julianCentury: Double): Double {
        val t = julianCentury
        /* Equation from Astronomical Algorithms page 144 */
        val term1 = 125.04452
        val term2 = 1934.136261 * t
        val term3 = 0.0020708 * t * t
        val term4 = t * t * t / 450000
        val omega = term1 - term2 + term3 + term4
        return unwindAngle(omega)
    }

    /* The mean anomaly of the sun. */
    fun meanSolarAnomaly(julianCentury: Double): Double {
        val t = julianCentury
        /* Equation from Astronomical Algorithms page 163 */
        val term1 = 357.52911
        val term2 = 35999.05029 * t
        val term3 = 0.0001537 * t * t
        val m = term1 + term2 - term3
        return unwindAngle(m)
    }

    /* The Sun's equation of the center in degrees. */
    fun solarEquationOfTheCenter(julianCentury: Double, meanAnomaly: Double): Double {
        val t = julianCentury
        /* Equation from Astronomical Algorithms page 164 */
        val mrad = degreesToRadians(meanAnomaly)
        val term1 = (1.914602 - (0.004817 * t) - (0.000014 * t * t)) * sin(mrad)
        val term2 = (0.019993 - (0.000101 * t)) * sin(2 * mrad)
        val term3 = 0.000289 * sin(3 * mrad)
        return term1 + term2 + term3
    }

    /* The apparent longitude of the Sun, referred to the true equinox of the date. */
    fun apparentSolarLongitude(julianCentury: Double, meanLongitude: Double): Double {
        val t = julianCentury
        val l0 = meanLongitude
        /* Equation from Astronomical Algorithms page 164 */
        val longitude = l0 + solarEquationOfTheCenter(t, meanSolarAnomaly(t))
        val omega = 125.04 - (1934.136 * t)
        val lambda = longitude - 0.00569 - (0.00478 * sin(degreesToRadians(omega)))
        return unwindAngle(lambda)
    }

    /* The mean obliquity of the ecliptic, formula adopted by the IAU. */
    fun meanObliquityOfTheEcliptic(julianCentury: Double): Double {
        val t = julianCentury
        /* Equation from Astronomical Algorithms page 147 */
        val term1 = 23.439291
        val term2 = 0.013004167 * t
        val term3 = 0.0000001639 * t * t
        val term4 = 0.0000005036 * t * t * t
        return term1 - term2 - term3 + term4
    }

    /* The mean obliquity of the ecliptic, corrected for the apparent position. */
    fun apparentObliquityOfTheEcliptic(
        julianCentury: Double,
        meanObliquityOfTheEcliptic: Double,
    ): Double {
        val t = julianCentury
        val epsilon0 = meanObliquityOfTheEcliptic
        /* Equation from Astronomical Algorithms page 165 */
        val o = 125.04 - (1934.136 * t)
        return epsilon0 + (0.00256 * cos(degreesToRadians(o)))
    }

    /* Mean sidereal time, the hour angle of the vernal equinox, in degrees. */
    fun meanSiderealTime(julianCentury: Double): Double {
        val t = julianCentury
        /* Equation from Astronomical Algorithms page 165 */
        val jd = (t * 36525) + 2451545.0
        val term1 = 280.46061837
        val term2 = 360.98564736629 * (jd - 2451545)
        val term3 = 0.000387933 * t * t
        val term4 = t * t * t / 38710000
        val theta = term1 + term2 + term3 - term4
        return unwindAngle(theta)
    }

    fun nutationInLongitude(
        julianCentury: Double,
        solarLongitude: Double,
        lunarLongitude: Double,
        ascendingNode: Double,
    ): Double {
        val l0 = solarLongitude
        val lp = lunarLongitude
        val omega = ascendingNode
        /* Equation from Astronomical Algorithms page 144 */
        val term1 = (-17.2 / 3600) * sin(degreesToRadians(omega))
        val term2 = (1.32 / 3600) * sin(2 * degreesToRadians(l0))
        val term3 = (0.23 / 3600) * sin(2 * degreesToRadians(lp))
        val term4 = (0.21 / 3600) * sin(2 * degreesToRadians(omega))
        return term1 - term2 - term3 + term4
    }

    fun nutationInObliquity(
        julianCentury: Double,
        solarLongitude: Double,
        lunarLongitude: Double,
        ascendingNode: Double,
    ): Double {
        val l0 = solarLongitude
        val lp = lunarLongitude
        val omega = ascendingNode
        /* Equation from Astronomical Algorithms page 144 */
        val term1 = (9.2 / 3600) * cos(degreesToRadians(omega))
        val term2 = (0.57 / 3600) * cos(2 * degreesToRadians(l0))
        val term3 = (0.10 / 3600) * cos(2 * degreesToRadians(lp))
        val term4 = (0.09 / 3600) * cos(2 * degreesToRadians(omega))
        return term1 + term2 + term3 - term4
    }

    fun altitudeOfCelestialBody(
        observerLatitude: Double,
        declination: Double,
        localHourAngle: Double,
    ): Double {
        val phi = observerLatitude
        val delta = declination
        val h = localHourAngle
        /* Equation from Astronomical Algorithms page 93 */
        val term1 = sin(degreesToRadians(phi)) * sin(degreesToRadians(delta))
        val term2 = cos(degreesToRadians(phi)) *
            cos(degreesToRadians(delta)) *
            cos(degreesToRadians(h))
        return radiansToDegrees(asin(term1 + term2))
    }

    fun approximateTransit(
        longitude: Double,
        siderealTime: Double,
        rightAscension: Double,
    ): Double {
        val l = longitude
        val theta0 = siderealTime
        val a2 = rightAscension
        /* Equation from page Astronomical Algorithms 102 */
        val lw = l * -1
        return normalizeToScale((a2 + lw - theta0) / 360, 1.0)
    }

    /* The time at which the sun is at its highest point in the sky (universal time). */
    fun correctedTransit(
        approximateTransit: Double,
        longitude: Double,
        siderealTime: Double,
        rightAscension: Double,
        previousRightAscension: Double?,
        nextRightAscension: Double,
    ): Double {
        val m0 = approximateTransit
        val l = longitude
        val theta0 = siderealTime
        val a2 = rightAscension
        val a1 = previousRightAscension
        val a3 = nextRightAscension
        /* Equation from page Astronomical Algorithms 102 */
        val lw = l * -1
        val theta = unwindAngle(theta0 + (360.985647 * m0))
        val a = unwindAngle(interpolateAngles(a2, a1, a3, m0))
        val h = quadrantShiftAngle(theta - lw - a)
        val dm = h / -360
        return (m0 + dm) * 24
    }

    /**
     * Whether the sun reaches [altitude] (degrees) on a day with the given
     * [declination] at [coordinates]: false in a polar day or night for the
     * sunrise altitude, or where twilight never ends for a twilight angle.
     * [correctedHourAngle] guards the `acos` domain, so it cannot report this.
     */
    fun hourAngleExists(altitude: Double, coordinates: Coordinates, declination: Double): Boolean {
        val term1 = sin(degreesToRadians(altitude)) -
            (sin(degreesToRadians(coordinates.latitude)) * sin(degreesToRadians(declination)))
        val term2 = cos(degreesToRadians(coordinates.latitude)) *
            cos(degreesToRadians(declination))
        return abs(term1 / term2) <= 1
    }

    fun correctedHourAngle(
        approximateTransit: Double?,
        angle: Double,
        coordinates: Coordinates,
        afterTransit: Boolean,
        siderealTime: Double,
        rightAscension: Double,
        previousRightAscension: Double?,
        nextRightAscension: Double,
        declination: Double,
        previousDeclination: Double?,
        nextDeclination: Double,
    ): Double {
        val m0 = approximateTransit
        val h02 = angle
        val theta0 = siderealTime
        val a2 = rightAscension
        val a1 = previousRightAscension
        val a3 = nextRightAscension
        val d2 = declination
        val d1 = previousDeclination
        val d3 = nextDeclination

        /* Equation from page Astronomical Algorithms 102 */
        val lw = coordinates.longitude * -1
        val term1 = sin(degreesToRadians(h02)) -
            (sin(degreesToRadians(coordinates.latitude)) * sin(degreesToRadians(d2)))
        val term2 = cos(degreesToRadians(coordinates.latitude)) * cos(degreesToRadians(d2))

        /* Guard acos domain: when |term1/term2| > 1, the sun does not reach the
           requested altitude at this location (e.g. polar regions). The value
           returned then is not a time: callers check [hourAngleExists] first. */
        val h021 = if (abs(term1 / term2) > 1) 1.0 else radiansToDegrees(acos(term1 / term2))

        val m = if (afterTransit) m0!! + (h021 / 360) else m0!! - (h021 / 360)
        val theta = unwindAngle(theta0 + (360.985647 * m))
        val a = unwindAngle(interpolateAngles(a2, a1, a3, m))
        val delta = interpolate(d2, d1, d3, m)
        val h = (theta - lw - a)
        val altitude = altitudeOfCelestialBody(coordinates.latitude, delta, h)
        val term3 = altitude - h02
        val term4 = 360 *
            cos(degreesToRadians(delta)) *
            cos(degreesToRadians(coordinates.latitude)) *
            sin(degreesToRadians(h))
        val dm = term3 / term4
        return (m + dm) * 24
    }

    /* Interpolation of a value given equidistant previous and next values. */
    fun interpolate(y2: Double, y1: Double?, y3: Double, n: Double): Double {
        /* Equation from Astronomical Algorithms page 24 */
        val a = y2 - (y1 ?: 0.0)
        val b = y3 - y2
        val c = b - a
        return y2 + ((n / 2) * (a + b + (n * c)))
    }

    /* Interpolation of three angles, accounting for angle unwinding. */
    fun interpolateAngles(y2: Double, y1: Double?, y3: Double, n: Double): Double {
        /* Equation from Astronomical Algorithms page 24 */
        val a = unwindAngle(y2 - (y1 ?: 0.0))
        val b = unwindAngle(y3 - y2)
        val c = b - a
        return y2 + ((n / 2) * (a + b + (n * c)))
    }

    /* The Julian Day for the given Gregorian date components. */
    fun julianDay(year: Int, month: Int, day: Int, hours: Double? = null): Double {
        /* Equation from Astronomical Algorithms page 60 */
        val h = hours ?: 0.0

        val y = if (month > 2) year else year - 1
        val m = if (month > 2) month else month + 12
        val d = day + (h / 24)

        val a = (y / 100.0).toInt()
        val b = (2 - a + (a / 4.0).toInt())

        val i0 = (365.25 * (y + 4716)).toInt()
        val i1 = (30.6001 * (m + 1)).toInt()

        return i0 + i1 + d + b - 1524.5
    }

    /* Julian century from the epoch. */
    fun julianCentury(julianDay: Double): Double =
        /* Equation from Astronomical Algorithms page 163 */
        (julianDay - 2451545.0) / 36525

    /* Whether or not a year is a leap year (has 366 days). */
    fun isLeapYear(year: Int): Boolean {
        if (year % 4 != 0) return false
        if (year % 100 == 0 && year % 400 != 0) return false
        return true
    }

    fun seasonAdjustedMorningTwilight(
        latitude: Double,
        dayOfYear: Int,
        year: Int,
        sunrise: Instant,
    ): Instant {
        val a = 75 + ((28.65 / 55.0) * abs(latitude))
        val b = 75 + ((19.44 / 55.0) * abs(latitude))
        val c = 75 + ((32.74 / 55.0) * abs(latitude))
        val d = 75 + ((48.10 / 55.0) * abs(latitude))
        val adjustment = seasonalAdjustment(a, b, c, d, dayOfYear, year, latitude)
        return dateByAddingSeconds(sunrise, dartRound(adjustment * -60.0).toLong())
    }

    fun seasonAdjustedEveningTwilight(
        latitude: Double,
        dayOfYear: Int,
        year: Int,
        sunset: Instant,
        shafaq: Shafaq = Shafaq.GENERAL,
    ): Instant {
        val a: Double
        val b: Double
        val c: Double
        val d: Double

        when (shafaq) {
            Shafaq.AHMER -> {
                a = 62 + ((17.4 / 55.0) * abs(latitude))
                b = 62 - ((7.16 / 55.0) * abs(latitude))
                c = 62 + ((5.12 / 55.0) * abs(latitude))
                d = 62 + ((19.44 / 55.0) * abs(latitude))
            }

            Shafaq.ABYAD -> {
                a = 75 + ((25.60 / 55.0) * abs(latitude))
                b = 75 + ((7.16 / 55.0) * abs(latitude))
                c = 75 + ((36.84 / 55.0) * abs(latitude))
                d = 75 + ((81.84 / 55.0) * abs(latitude))
            }

            Shafaq.GENERAL -> {
                a = 75 + ((25.60 / 55.0) * abs(latitude))
                b = 75 + ((2.050 / 55.0) * abs(latitude))
                c = 75 - ((9.210 / 55.0) * abs(latitude))
                d = 75 + ((6.140 / 55.0) * abs(latitude))
            }
        }

        val adjustment = seasonalAdjustment(a, b, c, d, dayOfYear, year, latitude)
        return dateByAddingSeconds(sunset, dartRound(adjustment * 60.0).toLong())
    }

    fun daysSinceSolstice(dayOfYear: Int, year: Int, latitude: Double): Int {
        var daysSinceSolstice: Int
        val northernOffset = 10
        val southernOffset = if (isLeapYear(year)) 173 else 172
        val daysInYear = if (isLeapYear(year)) 366 else 365

        if (latitude >= 0) {
            daysSinceSolstice = dayOfYear + northernOffset
            if (daysSinceSolstice >= daysInYear) {
                daysSinceSolstice -= daysInYear
            }
        } else {
            daysSinceSolstice = dayOfYear - southernOffset
            if (daysSinceSolstice < 0) {
                daysSinceSolstice += daysInYear
            }
        }

        return daysSinceSolstice
    }

    private fun seasonalAdjustment(
        a: Double,
        b: Double,
        c: Double,
        d: Double,
        dayOfYear: Int,
        year: Int,
        latitude: Double,
    ): Double {
        val dyy = daysSinceSolstice(dayOfYear, year, latitude)
        return when {
            dyy < 91 -> a + (b - a) / 91.0 * dyy
            dyy < 137 -> b + (c - b) / 46.0 * (dyy - 91)
            dyy < 183 -> c + (d - c) / 46.0 * (dyy - 137)
            dyy < 229 -> d + (c - d) / 46.0 * (dyy - 183)
            dyy < 275 -> c + (b - c) / 46.0 * (dyy - 229)
            else -> b + (a - b) / 91.0 * (dyy - 275)
        }
    }
}
