package com.prayertimetable.adhan.internal

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlin.math.floor
import kotlin.time.Instant

/**
 * Splits a decimal hour (e.g. `12.5125`) into hours/minutes/seconds.
 *
 * The UTC day is built from a [LocalDate] and the components are added as a
 * duration rather than passed to a calendar constructor: solar times routinely
 * land before 00:00 or after 24:00 UTC, which `LocalDateTime` rejects but
 * `DateTime.utc(...)` in Dart silently normalises.
 */
internal class TimeComponents(number: Double) {

    val hours: Int = floor(number).toInt()
    val minutes: Int = floor((number - hours) * 60).toInt()
    val seconds: Int = floor((number - (hours + minutes / 60.0)) * 60.0 * 60.0).toInt()

    fun utcInstant(date: LocalDate): Instant =
        date.atStartOfDayIn(TimeZone.UTC)
            .plus(hours * 3600L + minutes * 60L + seconds, DateTimeUnit.SECOND)
}
