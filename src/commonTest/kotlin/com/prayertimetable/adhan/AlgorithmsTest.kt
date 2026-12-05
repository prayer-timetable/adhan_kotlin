package com.prayertimetable.adhan

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private fun Instant.utcSecond(): Int = toLocalDateTime(TimeZone.UTC).second

/**
 * Platform-independent behaviour: ordering, adjustments, rounding, polar
 * handling and the geometry helpers. Timezone-dependent published values live
 * in `jvmTest`, where full IANA data is guaranteed.
 */
class AlgorithmsTest {

    private val raleigh = Coordinates(35.775, -78.6336)
    private val date = LocalDate(2015, 7, 12)

    private fun times(
        coordinates: Coordinates = raleigh,
        day: LocalDate = date,
        params: CalculationParameters = CalculationMethodParameters.northAmerica(),
        precision: Boolean = false,
    ) = PrayerTimes(coordinates, day, params, precision)

    @Test
    fun prayersAreOrdered() {
        val pt = times()
        assertTrue(pt.fajr < pt.sunrise)
        assertTrue(pt.sunrise < pt.dhuhr)
        assertTrue(pt.dhuhr < pt.asr)
        assertTrue(pt.asr < pt.maghrib)
        assertTrue(pt.maghrib < pt.isha)
        assertTrue(pt.sunset <= pt.maghrib)
    }

    @Test
    fun hanafiAsrIsLaterThanShafiAndOtherPrayersMatch() {
        val shafi = times(params = CalculationMethodParameters.muslimWorldLeague())
        val hanafi = times(
            params = CalculationMethodParameters.muslimWorldLeague()
                .copy(madhab = Madhab.HANAFI),
        )

        assertTrue(hanafi.asr > shafi.asr)
        assertEquals(shafi.fajr, hanafi.fajr)
        assertEquals(shafi.sunrise, hanafi.sunrise)
        assertEquals(shafi.dhuhr, hanafi.dhuhr)
        assertEquals(shafi.maghrib, hanafi.maghrib)
    }

    @Test
    fun adjustmentsShiftPrayerTimes() {
        val base = times()
        val adjusted = times(
            params = CalculationMethodParameters.northAmerica().copy(
                adjustments = mapOf(Prayer.FAJR to 2, Prayer.ISHA to -3),
            ),
        )

        assertEquals(2.0.minutes, adjusted.fajr - base.fajr)
        assertEquals((-3).minutes, adjusted.isha - base.isha)
    }

    @Test
    fun precisionFalseRoundsToWholeMinutes() {
        val rounded = times(precision = false)
        assertEquals(0, rounded.fajr.utcSecond())
        assertEquals(0, rounded.dhuhr.utcSecond())

        val precise = times(precision = true)
        val anySeconds = listOf(
            precise.fajr,
            precise.sunrise,
            precise.dhuhr,
            precise.asr,
            precise.maghrib,
            precise.isha,
        ).any { it.utcSecond() != 0 }
        assertTrue(anySeconds, "precision = true should keep sub-minute seconds")

        assertTrue((precise.fajr - rounded.fajr).absoluteValue <= 1.minutes)
    }

    @Test
    fun singaporePresetRoundsMinutesUp() {
        val params = CalculationMethodParameters.singapore()
        assertEquals(Rounding.UP, params.rounding)

        val coordinates = Coordinates(3.7333333333, 101.3833333333)
        val day = LocalDate(2021, 6, 14)
        val rounded = PrayerTimes(coordinates, day, params, precision = false)
        val precise = PrayerTimes(coordinates, day, params, precision = true)

        assertEquals(0, rounded.fajr.utcSecond())
        assertTrue(rounded.fajr >= precise.fajr, "Rounding.UP must never move a time earlier")
        assertTrue(rounded.fajr - precise.fajr < 1.minutes)
    }

    @Test
    fun currentAndNextPrayerWrapAroundMidnight() {
        val pt = times()

        val beforeFajr = pt.fajr - 1.hours
        assertEquals(Prayer.ISHA_BEFORE, pt.currentPrayer(beforeFajr))
        assertEquals(Prayer.FAJR, pt.nextPrayer(beforeFajr))

        val afterIsha = pt.isha + 1.hours
        assertEquals(Prayer.ISHA, pt.currentPrayer(afterIsha))
        assertEquals(Prayer.FAJR_AFTER, pt.nextPrayer(afterIsha))

        val betweenDhuhrAsr = pt.dhuhr + 30.minutes
        assertEquals(Prayer.DHUHR, pt.currentPrayer(betweenDhuhrAsr))
        assertEquals(Prayer.ASR, pt.nextPrayer(betweenDhuhrAsr))

        val afterFajr = pt.fajr + 1.minutes
        assertEquals(Prayer.FAJR, pt.currentPrayer(afterFajr))
        assertEquals(Prayer.SUNRISE, pt.nextPrayer(afterFajr))
    }

    @Test
    fun timeForPrayerReturnsEveryField() {
        val pt = times()
        assertEquals(pt.fajr, pt.timeForPrayer(Prayer.FAJR))
        assertEquals(pt.sunrise, pt.timeForPrayer(Prayer.SUNRISE))
        assertEquals(pt.dhuhr, pt.timeForPrayer(Prayer.DHUHR))
        assertEquals(pt.asr, pt.timeForPrayer(Prayer.ASR))
        assertEquals(pt.maghrib, pt.timeForPrayer(Prayer.MAGHRIB))
        assertEquals(pt.isha, pt.timeForPrayer(Prayer.ISHA))
        assertEquals(pt.ishaBefore, pt.timeForPrayer(Prayer.ISHA_BEFORE))
        assertEquals(pt.fajrAfter, pt.timeForPrayer(Prayer.FAJR_AFTER))
    }

    @Test
    fun ishaBeforeAndFajrAfterBracketTonight() {
        val pt = times()
        assertTrue(pt.ishaBefore < pt.fajr)
        assertTrue(pt.fajrAfter > pt.isha)
    }

    @Test
    fun sunnahNightTimesAreOrdered() {
        val pt = times()
        val sunnah = SunnahTimes(pt)

        assertTrue(sunnah.middleOfTheNight > pt.maghrib)
        assertTrue(sunnah.lastThirdOfTheNight > sunnah.middleOfTheNight)
        assertTrue(sunnah.middleOfTheNight < pt.fajrAfter)
    }

    @Test
    fun strongerFajrAngleGivesEarlierFajr() {
        val mwl = times(params = CalculationMethodParameters.muslimWorldLeague())
        val isna = times(params = CalculationMethodParameters.northAmerica())
        assertTrue(mwl.fajr < isna.fajr)
    }

    @Test
    fun moonsightingAbove55DegreesStaysOrdered() {
        val oslo = Coordinates(59.9139, 10.7522)
        val params = CalculationMethodParameters.moonsightingCommittee()
            .copy(highLatitudeRule = HighLatitudeRule.SEVENTH_OF_THE_NIGHT)
        val pt = PrayerTimes(oslo, LocalDate(2020, 6, 15), params)

        assertTrue(pt.fajr < pt.sunrise)
        assertTrue(pt.sunrise < pt.dhuhr)
        assertTrue(pt.dhuhr < pt.asr)
        assertTrue(pt.asr < pt.maghrib)
        assertTrue(pt.maghrib < pt.isha)
    }

    @Test
    fun polarNightWithAqrabYaumProducesAdjacentDays() {
        val tromso = Coordinates(69.6492, 18.9553)
        val params = CalculationMethodParameters.muslimWorldLeague()
            .copy(polarCircleResolution = PolarCircleResolution.AQRAB_YAUM)
        val pt = PrayerTimes(tromso, LocalDate(2026, 12, 21), params)

        assertTrue(pt.fajr < pt.sunrise)
        assertTrue(pt.sunrise < pt.dhuhr)
        assertTrue(pt.dhuhr < pt.maghrib)
        assertTrue(pt.maghrib < pt.isha)
        assertTrue((pt.fajrAfter - pt.isha).absoluteValue <= 24.hours)
        assertTrue((pt.fajr - pt.ishaBefore).absoluteValue <= 24.hours)
    }

    @Test
    fun polarDayWithAqrabBaladProducesAdjacentDays() {
        val tromso = Coordinates(69.6492, 18.9553)
        val params = CalculationMethodParameters.muslimWorldLeague()
            .copy(polarCircleResolution = PolarCircleResolution.AQRAB_BALAD)
        val pt = PrayerTimes(tromso, LocalDate(2026, 6, 21), params)

        assertTrue(pt.fajr < pt.sunrise)
        assertTrue(pt.sunrise < pt.dhuhr)
        assertTrue(pt.dhuhr < pt.maghrib)
        assertTrue(pt.maghrib < pt.isha)
        assertTrue((pt.fajrAfter - pt.isha).absoluteValue <= 24.hours)
        assertTrue((pt.fajr - pt.ishaBefore).absoluteValue <= 24.hours)
    }

    @Test
    fun polarResolutionOnlyChangesPolarDays() {
        val tromso = Coordinates(69.6492, 18.9553)

        fun sunrise(day: LocalDate, resolution: PolarCircleResolution) = PrayerTimes(
            tromso,
            day,
            CalculationMethodParameters.muslimWorldLeague()
                .copy(polarCircleResolution = resolution),
        ).sunrise

        assertEquals(
            sunrise(LocalDate(2026, 3, 21), PolarCircleResolution.AQRAB_BALAD),
            sunrise(LocalDate(2026, 3, 21), PolarCircleResolution.UNRESOLVED),
        )
        assertTrue(
            sunrise(LocalDate(2026, 6, 21), PolarCircleResolution.AQRAB_BALAD) !=
                sunrise(LocalDate(2026, 6, 21), PolarCircleResolution.UNRESOLVED),
        )
    }

    @Test
    fun highLatitudeRulesAreOrdered() {
        val edinburgh = Coordinates(55.9533, -3.1883)
        val day = LocalDate(2015, 6, 15)

        val middle = PrayerTimes(
            edinburgh,
            day,
            CalculationMethodParameters.muslimWorldLeague()
                .copy(highLatitudeRule = HighLatitudeRule.MIDDLE_OF_THE_NIGHT),
        )
        val seventh = PrayerTimes(
            edinburgh,
            day,
            CalculationMethodParameters.muslimWorldLeague()
                .copy(highLatitudeRule = HighLatitudeRule.SEVENTH_OF_THE_NIGHT),
        )

        assertTrue(seventh.isha <= middle.isha)
    }

    @Test
    fun highLatitudeRecommendationFollowsLatitude() {
        assertEquals(
            HighLatitudeRule.SEVENTH_OF_THE_NIGHT,
            HighLatitudeRule.recommended(Coordinates(55.0, 0.0)),
        )
        assertEquals(
            HighLatitudeRule.MIDDLE_OF_THE_NIGHT,
            HighLatitudeRule.recommended(Coordinates(40.0, 0.0)),
        )
    }

    @Test
    fun coordinatesAreValidated() {
        assertFailsWith<IllegalArgumentException> { Coordinates(91.0, 0.0) }
        assertFailsWith<IllegalArgumentException> { Coordinates(0.0, 181.0) }
        assertEquals(Coordinates(1.0, 2.0), Coordinates(1.0, 2.0))
    }

    @Test
    fun nightPortionsFollowTheRule() {
        val base = CalculationMethodParameters.other()

        val middle = base.copy(highLatitudeRule = HighLatitudeRule.MIDDLE_OF_THE_NIGHT)
        assertEquals(0.5, middle.nightPortions().getValue(Prayer.FAJR))
        assertEquals(0.5, middle.nightPortions().getValue(Prayer.ISHA))

        val seventh = base.copy(highLatitudeRule = HighLatitudeRule.SEVENTH_OF_THE_NIGHT)
        assertEquals(1.0 / 7.0, seventh.nightPortions().getValue(Prayer.FAJR))
        assertEquals(1.0 / 7.0, seventh.nightPortions().getValue(Prayer.ISHA))

        val twilight = base.copy(
            fajrAngle = 18.0,
            ishaAngle = 17.0,
            highLatitudeRule = HighLatitudeRule.TWILIGHT_ANGLE,
        )
        assertEquals(18.0 / 60.0, twilight.nightPortions().getValue(Prayer.FAJR))
        assertEquals(17.0 / 60.0, twilight.nightPortions().getValue(Prayer.ISHA))
    }

    @Test
    fun prayerEnumIsComplete() {
        assertEquals(8, Prayer.entries.size)
        assertContains(Prayer.entries, Prayer.ISHA_BEFORE)
        assertContains(Prayer.entries, Prayer.FAJR_AFTER)
    }

    @Test
    fun qiblaMatchesKnownDirections() {
        assertEquals(55.82, Qibla.qibla(Coordinates(35.78056, -78.6389)), 0.1)
        assertEquals(28.02, Qibla.qibla(Coordinates(-39.231, 12.412)), 0.1)
        assertEquals(118.99, Qibla.qibla(Coordinates(51.5074, -0.1278)), 0.1)
        assertFalse(Qibla.qibla(Qibla.MAKKAH).isNaN())
    }
}
