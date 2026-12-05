package com.prayertimetable.adhan

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Daylight-saving edge cases ported from `adhan_dart`'s
 * `date_utils_dst_test.dart`. Adhan Kotlin takes a [LocalDate], so calendar
 * arithmetic is inherently DST-free; what still has to hold is that the
 * computed instants stay ordered around a clock change.
 */
class DstBoundaryTest {

    @Test
    fun prayersStayOrderedOnTheMidnightSpringChangeInCairo() {
        // Africa/Cairo moves the clock forward at 00:00 on 2026-04-23.
        val pt = PrayerTimes(
            Coordinates(30.0444, 31.2357),
            LocalDate(2026, 4, 23),
            CalculationMethodParameters.egyptian(),
        )

        assertTrue(pt.fajr < pt.sunrise)
        assertTrue(pt.sunrise < pt.dhuhr)
        assertTrue(pt.maghrib < pt.isha)
        assertTrue(pt.fajrAfter > pt.isha)
        assertTrue(pt.ishaBefore < pt.fajr)
    }

    @Test
    fun prayersStayOrderedOnTheAutumnClockChangeInBrussels() {
        val pt = PrayerTimes(
            Coordinates(50.8503, 4.3517),
            LocalDate(2026, 10, 25),
            CalculationMethodParameters.muslimWorldLeague(),
        )

        assertTrue(pt.fajr < pt.sunrise)
        assertTrue(pt.maghrib < pt.isha)
        assertTrue(pt.fajrAfter > pt.maghrib)
    }

    @Test
    fun neighbouringDaysAreAdjacentAcrossADstChange() {
        val zone = TimeZone.of("Europe/Brussels")
        val day = LocalDate(2026, 10, 25)
        val params = CalculationMethodParameters.muslimWorldLeague()

        val today = PrayerTimes(Coordinates(50.8503, 4.3517), day, params)
        val tomorrow = PrayerTimes(Coordinates(50.8503, 4.3517), LocalDate(2026, 10, 26), params)

        // fajrAfter is tomorrow's Fajr, computed from tomorrow's own solar day.
        assertEquals(tomorrow.fajr, today.fajrAfter)

        val localFajr = today.fajr.toLocalDateTime(zone)
        val localFajrTomorrow = today.fajrAfter.toLocalDateTime(zone)
        assertEquals(day.day + 1, localFajrTomorrow.day)
        assertTrue(localFajrTomorrow > localFajr)
    }
}
