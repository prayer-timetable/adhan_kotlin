package com.prayertimetable.adhan

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.assertTrue
import kotlin.time.Instant

/** `"HH:mm"` for [instant] in the IANA [zoneId]. */
internal fun timeString(instant: Instant, zoneId: String): String {
    val local = instant.toLocalDateTime(TimeZone.of(zoneId))
    val h = local.hour.toString().padStart(2, '0')
    val m = local.minute.toString().padStart(2, '0')
    return "$h:$m"
}

/** Minutes since local midnight for [instant] in the IANA [zoneId]. */
internal fun minutesOfDay(instant: Instant, zoneId: String): Int {
    val local = instant.toLocalDateTime(TimeZone.of(zoneId))
    return local.hour * 60 + local.minute
}

private fun toMinutes(value: String): Int {
    val parts = value.split(':')
    return parts[0].toInt() * 60 + parts[1].toInt()
}

/** Asserts [actual] is within [minutes] of [expected] (`"HH:mm"`). */
internal fun assertWithinMinutes(expected: String, actual: String, minutes: Int) {
    val delta = kotlin.math.abs(toMinutes(actual) - toMinutes(expected))
    assertTrue(
        delta <= minutes,
        "expected $actual to be within $minutes minute(s) of $expected",
    )
}
