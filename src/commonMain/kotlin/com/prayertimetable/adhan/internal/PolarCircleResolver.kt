package com.prayertimetable.adhan.internal

import com.prayertimetable.adhan.Coordinates
import com.prayertimetable.adhan.PolarCircleResolution
import kotlinx.datetime.LocalDate
import kotlin.math.abs

private const val LATITUDE_VARIATION_STEP = 0.5
private const val UNSAFE_LATITUDE = 65.0
private const val MAX_SEARCH_DAYS = 183 // (365 / 2).ceil()

internal class PolarCircleResolvedValues(
    val date: LocalDate,
    val tomorrow: LocalDate,
    val coordinates: Coordinates,
    val solarTime: SolarTime,
    val tomorrowSolarTime: SolarTime,
)

private fun isValidSolarTime(solarTime: SolarTime): Boolean = solarTime.hasSunriseAndSunset

/**
 * Walk outward from [date] (+1, -1, +2, -2 …) until a day where the sun both
 * rises and sets is found. Mirrors the Dart recursion exactly.
 */
private fun aqrabYaumResolver(
    coordinates: Coordinates,
    date: LocalDate,
): PolarCircleResolvedValues? {
    var daysAdded = 1
    var direction = 1

    while (daysAdded <= MAX_SEARCH_DAYS) {
        val testDate = dateByAddingDays(date, direction * daysAdded)
        val tomorrow = dateByAddingDays(testDate, 1)
        val solarTime = SolarTime(testDate, coordinates)
        val tomorrowSolarTime = SolarTime(tomorrow, coordinates)

        if (isValidSolarTime(solarTime) && isValidSolarTime(tomorrowSolarTime)) {
            return PolarCircleResolvedValues(
                date = date,
                tomorrow = tomorrow,
                coordinates = coordinates,
                solarTime = solarTime,
                tomorrowSolarTime = tomorrowSolarTime,
            )
        }

        if (direction > 0) {
            direction = -1
        } else {
            direction = 1
            daysAdded += 1
        }
    }

    return null
}

/**
 * Move the latitude toward the equator in 0.5° steps until sunrise and sunset
 * exist, giving up once |latitude| drops below 65°.
 */
private fun aqrabBaladResolver(
    coordinates: Coordinates,
    date: LocalDate,
    latitude: Double,
): PolarCircleResolvedValues? {
    val adjusted = Coordinates(latitude, coordinates.longitude)
    val solarTime = SolarTime(date, adjusted)
    val tomorrow = dateByAddingDays(date, 1)
    val tomorrowSolarTime = SolarTime(tomorrow, adjusted)

    if (!isValidSolarTime(solarTime) || !isValidSolarTime(tomorrowSolarTime)) {
        return if (abs(latitude) >= UNSAFE_LATITUDE) {
            val sign = if (latitude >= 0) 1 else -1
            aqrabBaladResolver(
                coordinates,
                date,
                latitude - sign * LATITUDE_VARIATION_STEP,
            )
        } else {
            null
        }
    }

    return PolarCircleResolvedValues(
        date = date,
        tomorrow = tomorrow,
        coordinates = adjusted,
        solarTime = solarTime,
        tomorrowSolarTime = tomorrowSolarTime,
    )
}

/**
 * Resolves solar times for a date and coordinates that may be in a polar
 * region where sunrise/sunset cannot be computed. Returns the unresolved
 * values when the strategy cannot help.
 */
internal fun resolvePolarCircle(
    resolver: PolarCircleResolution,
    date: LocalDate,
    coordinates: Coordinates,
): PolarCircleResolvedValues {
    val tomorrow = dateByAddingDays(date, 1)
    val defaultReturn = PolarCircleResolvedValues(
        date = date,
        tomorrow = tomorrow,
        coordinates = coordinates,
        solarTime = SolarTime(date, coordinates),
        tomorrowSolarTime = SolarTime(tomorrow, coordinates),
    )

    return when (resolver) {
        PolarCircleResolution.AQRAB_YAUM ->
            aqrabYaumResolver(coordinates, date) ?: defaultReturn

        PolarCircleResolution.AQRAB_BALAD -> {
            val latitude = coordinates.latitude
            val sign = if (latitude >= 0) 1 else -1
            aqrabBaladResolver(
                coordinates,
                date,
                latitude - sign * LATITUDE_VARIATION_STEP,
            ) ?: defaultReturn
        }

        PolarCircleResolution.UNRESOLVED -> defaultReturn
    }
}
