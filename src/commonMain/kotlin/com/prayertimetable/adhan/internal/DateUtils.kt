package com.prayertimetable.adhan.internal

import com.prayertimetable.adhan.Rounding
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

internal fun dateByAddingDays(date: LocalDate, days: Int): LocalDate = date.plus(days, DateTimeUnit.DAY)

internal fun dateByAddingSeconds(date: Instant, seconds: Long): Instant =
    date.plus(seconds, DateTimeUnit.SECOND)

/** Calendar day of year (1-based), independent of any time zone or DST. */
internal fun dayOfYear(date: LocalDate): Int = date.dayOfYear

/**
 * Round a time to the minute exactly like `adhan_dart`'s `roundedMinute`:
 * `precision = true` keeps sub-minute resolution, `Rounding.NONE` also returns
 * the time untouched, `Rounding.UP` always steps to the next minute and
 * `Rounding.NEAREST` rounds at 30 seconds.
 */
internal fun roundedMinute(
    date: Instant,
    precision: Boolean = true,
    rounding: Rounding = Rounding.NEAREST,
): Instant {
    if (precision) return date
    if (rounding == Rounding.NONE) return date

    val seconds = date.toLocalDateTime(TimeZone.UTC).second % 60
    val offset = if (rounding == Rounding.UP) {
        if (seconds > 0) 60 - seconds else 0
    } else {
        if (seconds >= 30) 60 - seconds else -seconds
    }
    return dateByAddingSeconds(date, offset.toLong())
}
