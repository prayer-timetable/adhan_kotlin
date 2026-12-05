package com.prayertimetable.adhan

import com.prayertimetable.adhan.internal.roundedMinute
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import kotlin.math.floor
import kotlin.time.Instant

/**
 * The two sunnah night times: the middle of the night and the last third.
 *
 * ```kotlin
 * val sunnah = SunnahTimes(prayerTimes)
 * val middle = sunnah.middleOfTheNight.toLocalDateTime(TimeZone.of("Europe/Dublin"))
 * ```
 *
 * @param precision when `true` (the default) times keep second precision,
 *   otherwise they are rounded to the nearest minute.
 */
public class SunnahTimes(
    prayerTimes: PrayerTimes,
    public val precision: Boolean = true,
) {

    /** Midpoint between Maghrib and the next Fajr. */
    public val middleOfTheNight: Instant

    /** Last third of the night between Maghrib and the next Fajr. */
    public val lastThirdOfTheNight: Instant

    init {
        val nextDay = prayerTimes.date.plus(1, DateTimeUnit.DAY)
        val nextDayPrayerTimes = PrayerTimes(
            coordinates = prayerTimes.coordinates,
            date = nextDay,
            calculationParameters = prayerTimes.calculationParameters,
            precision = precision,
        )

        val nightDuration = (nextDayPrayerTimes.fajr - prayerTimes.maghrib).inWholeSeconds
        val maghrib = prayerTimes.maghrib

        middleOfTheNight = roundedMinute(
            maghrib.plus(floor(nightDuration / 2.0).toLong(), DateTimeUnit.SECOND),
            precision = precision,
        )
        lastThirdOfTheNight = roundedMinute(
            maghrib.plus(floor(nightDuration * (2.0 / 3.0)).toLong(), DateTimeUnit.SECOND),
            precision = precision,
        )
    }

    override fun toString(): String =
        "SunnahTimes(middleOfTheNight: $middleOfTheNight, " +
            "lastThirdOfTheNight: $lastThirdOfTheNight)"
}
