package com.prayertimetable.adhan

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Published-value regression suite ported from `adhan_dart`'s
 * `prayer_times_test.dart`, `locations_test.dart` and
 * `calculation_parameters_test.dart`. Runs on the JVM so the full IANA
 * timezone database is available.
 */
class PublishedValuesTest {

    private fun times(
        zone: String,
        coordinates: Coordinates,
        year: Int,
        month: Int,
        day: Int,
        params: CalculationParameters,
        precision: Boolean = false,
    ) = PrayerTimes(coordinates, LocalDate(year, month, day), params, precision)

    private fun assertTimes(
        zone: String,
        pt: PrayerTimes,
        fajr: String,
        sunrise: String,
        dhuhr: String,
        asr: String,
        maghrib: String,
        isha: String,
    ) {
        assertEquals(fajr, timeString(pt.fajr, zone), "Fajr")
        assertEquals(sunrise, timeString(pt.sunrise, zone), "Sunrise")
        assertEquals(dhuhr, timeString(pt.dhuhr, zone), "Dhuhr")
        assertEquals(asr, timeString(pt.asr, zone), "Asr")
        assertEquals(maghrib, timeString(pt.maghrib, zone), "Maghrib")
        assertEquals(isha, timeString(pt.isha, zone), "Isha")
    }

    @Test
    fun northAmericaRaleighHanafi() {
        val pt = times(
            "America/New_York", Coordinates(35.775, -78.6336), 2015, 7, 12,
            CalculationMethodParameters.northAmerica().copy(madhab = Madhab.HANAFI),
        )
        assertTimes("America/New_York", pt, "04:42", "06:08", "13:21", "18:22", "20:32", "21:57")
    }

    @Test
    fun muslimWorldLeagueRaleigh() {
        val pt = times(
            "America/New_York", Coordinates(35.775, -78.6336), 2015, 12, 1,
            CalculationMethodParameters.muslimWorldLeague(),
        )
        assertTimes("America/New_York", pt, "05:35", "07:06", "12:05", "14:42", "17:01", "18:26")
    }

    @Test
    fun moonsightingCommitteeRaleigh() {
        val pt = times(
            "America/New_York", Coordinates(35.775, -78.6336), 2016, 1, 31,
            CalculationMethodParameters.moonsightingCommittee(),
        )
        assertTimes("America/New_York", pt, "05:48", "07:16", "12:33", "15:20", "17:43", "19:05")
    }

    @Test
    fun moonsightingCommitteeOsloHanafi() {
        val pt = times(
            "Europe/Oslo", Coordinates(59.9094, 10.7349), 2016, 1, 1,
            CalculationMethodParameters.moonsightingCommittee().copy(madhab = Madhab.HANAFI),
        )
        assertTimes("Europe/Oslo", pt, "07:34", "09:19", "12:25", "13:36", "15:25", "17:02")
    }

    @Test
    fun turkiyeIstanbul() {
        val zone = "Europe/Istanbul"
        val pt = times(
            zone, Coordinates(41.005616, 28.97638), 2020, 4, 16,
            CalculationMethodParameters.turkiye(),
        )
        assertEquals("04:44", timeString(pt.fajr, zone))
        assertEquals("06:16", timeString(pt.sunrise, zone))
        assertEquals("13:09", timeString(pt.dhuhr, zone))
        assertWithinMinutes("16:53", timeString(pt.asr, zone), 1)
        assertEquals("19:52", timeString(pt.maghrib, zone))
        assertWithinMinutes("21:19", timeString(pt.isha, zone), 1)
    }

    @Test
    fun egyptianCairo() {
        val pt = times(
            "Africa/Cairo", Coordinates(30.028703, 31.249528), 2020, 1, 1,
            CalculationMethodParameters.egyptian(),
        )
        assertTimes("Africa/Cairo", pt, "05:18", "06:51", "11:59", "14:47", "17:06", "18:29")
    }

    @Test
    fun singaporeKualaLumpur() {
        val zone = "Asia/Kuala_Lumpur"
        val pt = times(
            zone, Coordinates(3.7333333333, 101.3833333333), 2021, 6, 14,
            CalculationMethodParameters.singapore(),
        )
        assertWithinMinutes("05:41", timeString(pt.fajr, zone), 1)
        assertEquals("07:05", timeString(pt.sunrise, zone))
        assertEquals("13:16", timeString(pt.dhuhr, zone))
        assertEquals("16:42", timeString(pt.asr, zone))
        assertEquals("19:25", timeString(pt.maghrib, zone))
        assertEquals("20:41", timeString(pt.isha, zone))
    }

    @Test
    fun ummAlQuraMakkah() {
        val zone = "Asia/Riyadh"
        val coordinates = Coordinates(21.427009, 39.828685)

        assertTimes(
            zone,
            times(zone, coordinates, 2016, 1, 5, CalculationMethodParameters.ummAlQura()),
            "05:38", "07:00", "12:26", "15:31", "17:52", "19:22",
        )
        assertTimes(
            zone,
            times(zone, coordinates, 2016, 7, 8, CalculationMethodParameters.ummAlQura()),
            "04:18", "05:45", "12:26", "15:43", "19:07", "20:37",
        )
        assertTimes(
            zone,
            times(zone, coordinates, 2016, 11, 5, CalculationMethodParameters.ummAlQura()),
            "05:08", "06:26", "12:04", "15:18", "17:42", "19:12",
        )
    }

    @Test
    fun qatarDoha() {
        val zone = "Asia/Qatar"
        val coordinates = Coordinates(25.283897, 51.528770)

        assertTimes(
            zone,
            times(zone, coordinates, 2016, 1, 1, CalculationMethodParameters.qatar()),
            "04:58", "06:19", "11:37", "14:35", "16:55", "18:25",
        )
        assertTimes(
            zone,
            times(zone, coordinates, 2016, 6, 1, CalculationMethodParameters.qatar()),
            "03:15", "04:43", "11:32", "14:56", "18:20", "19:50",
        )
        assertTimes(
            zone,
            times(zone, coordinates, 2016, 10, 1, CalculationMethodParameters.qatar()),
            "04:10", "05:26", "11:23", "14:47", "17:20", "18:50",
        )
    }

    @Test
    fun dubaiMethod() {
        val zone = "Asia/Dubai"
        val coordinates = Coordinates(25.263056, 55.297222)

        fun check(year: Int, month: Int, day: Int, times: List<String>) {
            val pt = times(zone, coordinates, year, month, day, CalculationMethodParameters.dubai())
            listOf(pt.fajr, pt.sunrise, pt.dhuhr, pt.asr, pt.maghrib, pt.isha)
                .forEachIndexed { i, instant ->
                    assertWithinMinutes(times[i], timeString(instant, zone), 1)
                }
        }

        check(2016, 1, 1, listOf("05:42", "07:01", "12:25", "15:24", "17:44", "19:03"))
        check(2016, 7, 1, listOf("04:02", "05:29", "12:25", "15:48", "19:16", "20:43"))
    }

    @Test
    fun kuwaitMethod() {
        val zone = "Asia/Kuwait"
        val coordinates = Coordinates(29.370865, 47.979139)

        fun check(year: Int, month: Int, day: Int, times: List<String>) {
            val pt = times(zone, coordinates, year, month, day, CalculationMethodParameters.kuwait())
            listOf(pt.fajr, pt.sunrise, pt.dhuhr, pt.asr, pt.maghrib, pt.isha)
                .forEachIndexed { i, instant ->
                    assertWithinMinutes(times[i], timeString(instant, zone), 2)
                }
        }

        check(2016, 1, 1, listOf("05:18", "06:42", "11:51", "14:42", "17:01", "18:23"))
        check(2016, 7, 1, listOf("03:16", "04:52", "11:52", "15:26", "18:52", "20:23"))
    }

    @Test
    fun moonsightingCommitteeLondonHanafi() {
        val zone = "Europe/London"
        val coordinates = Coordinates(51.507194, -0.116711)
        val params = CalculationMethodParameters.moonsightingCommittee()
            .copy(madhab = Madhab.HANAFI)

        assertTimes(
            zone, times(zone, coordinates, 2016, 1, 1, params),
            "06:25", "08:06", "12:09", "14:15", "16:05", "17:38",
        )
        assertTimes(
            zone, times(zone, coordinates, 2016, 6, 1, params),
            "02:55", "04:49", "13:03", "18:31", "21:12", "22:23",
        )
        assertTimes(
            zone, times(zone, coordinates, 2016, 12, 1, params),
            "06:04", "07:44", "11:55", "14:07", "15:58", "17:29",
        )
    }

    @Test
    fun tehranMethod() {
        val zone = "Asia/Tehran"
        val coordinates = Coordinates(35.715298, 51.404343)

        fun check(year: Int, month: Int, day: Int, times: List<String>) {
            val pt = times(zone, coordinates, year, month, day, CalculationMethodParameters.tehran())
            listOf(pt.fajr, pt.sunrise, pt.dhuhr, pt.asr, pt.maghrib, pt.isha)
                .forEachIndexed { i, instant ->
                    assertWithinMinutes(times[i], timeString(instant, zone), 1)
                }
        }

        check(2018, 1, 1, listOf("05:44", "07:14", "12:08", "14:44", "17:22", "18:12"))
        check(2018, 7, 1, listOf("04:06", "05:52", "13:08", "16:57", "20:45", "21:45"))
    }

    @Test
    fun turkiyeAnkaraBimonthly() {
        val zone = "Europe/Istanbul"
        val coordinates = Coordinates(39.939382, 32.819713)

        fun check(year: Int, month: Int, day: Int, times: List<String>) {
            val pt = times(zone, coordinates, year, month, day, CalculationMethodParameters.turkiye())
            listOf(pt.fajr, pt.sunrise, pt.dhuhr, pt.asr, pt.maghrib, pt.isha)
                .forEachIndexed { i, instant ->
                    assertWithinMinutes(times[i], timeString(instant, zone), 2)
                }
        }

        check(2019, 1, 1, listOf("06:33", "08:03", "12:57", "15:20", "17:40", "19:05"))
        check(2019, 6, 1, listOf("03:24", "05:15", "12:51", "16:48", "20:17", "22:00"))
        check(2019, 12, 1, listOf("06:14", "07:43", "12:42", "15:10", "17:31", "18:55"))
    }

    @Test
    fun highLatitudeRuleEdinburgh() {
        val zone = "Europe/London"
        val coordinates = Coordinates(55.983226, -3.216649)

        val seventh = times(
            zone, coordinates, 2020, 6, 15,
            CalculationMethodParameters.muslimWorldLeague()
                .copy(highLatitudeRule = HighLatitudeRule.SEVENTH_OF_THE_NIGHT),
        )
        assertTimes(zone, seventh, "03:31", "04:26", "13:14", "17:46", "22:01", "22:56")

        val twilight = times(
            zone, coordinates, 2020, 6, 15,
            CalculationMethodParameters.muslimWorldLeague()
                .copy(highLatitudeRule = HighLatitudeRule.TWILIGHT_ANGLE),
        )
        assertTimes(zone, twilight, "02:31", "04:26", "13:14", "17:46", "22:01", "23:50")
    }

    @Test
    fun madhabComparisonRaleigh() {
        val zone = "America/New_York"
        val coordinates = Coordinates(35.775, -78.6336)
        val date = LocalDate(2015, 12, 1)

        val shafi = PrayerTimes(
            coordinates, date, CalculationMethodParameters.muslimWorldLeague().copy(madhab = Madhab.SHAFI),
        )
        val hanafi = PrayerTimes(
            coordinates, date, CalculationMethodParameters.muslimWorldLeague().copy(madhab = Madhab.HANAFI),
        )

        assertEquals("14:42", timeString(shafi.asr, zone))
        assertEquals("15:22", timeString(hanafi.asr, zone))
        assertTrue(shafi.asr < hanafi.asr)
    }

    @Test
    fun tenMinuteAdjustmentOnEveryPrayer() {
        val zone = "America/New_York"
        val coordinates = Coordinates(35.775, -78.6336)
        val all = Prayer.entries
            .filter { it != Prayer.ISHA_BEFORE && it != Prayer.FAJR_AFTER }
            .associateWith { 10 }
        val pt = times(
            zone, coordinates, 2015, 12, 1,
            CalculationMethodParameters.muslimWorldLeague().copy(adjustments = all),
        )
        assertTimes(zone, pt, "05:45", "07:16", "12:15", "14:52", "17:11", "18:36")
    }

    @Test
    fun sunnahTimesRaleigh() {
        val zone = "America/New_York"
        val pt = times(
            zone, Coordinates(35.775, -78.6336), 2015, 7, 12,
            CalculationMethodParameters.northAmerica().copy(madhab = Madhab.HANAFI),
        )
        val sunnah = SunnahTimes(pt)

        val middle = sunnah.middleOfTheNight.toLocalDateTime(TimeZone.of(zone))
        assertEquals(7, middle.month.ordinal + 1)
        assertEquals(13, middle.day)
        assertEquals(0, middle.hour)
        assertTrue(kotlin.math.abs(middle.minute - 37) <= 1, "middle of night minute ${middle.minute}")

        val lastThird = sunnah.lastThirdOfTheNight.toLocalDateTime(TimeZone.of(zone))
        assertEquals(13, lastThird.day)
        assertEquals(1, lastThird.hour)
        assertEquals(59, lastThird.minute)
    }

    @Test
    fun sunnahTimesLondon() {
        val zone = "Europe/London"
        val pt = times(
            zone, Coordinates(51.5074, -0.1278), 2016, 12, 31,
            CalculationMethodParameters.moonsightingCommittee(),
        )
        val sunnah = SunnahTimes(pt)

        val middle = sunnah.middleOfTheNight.toLocalDateTime(TimeZone.of(zone))
        assertEquals(31, middle.day)
        assertEquals(23, middle.hour)
        assertTrue(kotlin.math.abs(middle.minute - 14) <= 1, "middle of night minute ${middle.minute}")

        val lastThird = sunnah.lastThirdOfTheNight.toLocalDateTime(TimeZone.of(zone))
        assertEquals(1, lastThird.month.ordinal + 1)
        assertEquals(1, lastThird.day)
        assertEquals(1, lastThird.hour)
        assertEquals(38, lastThird.minute)
    }

    // ---------------------------------------------------------------
    // Location regression anchors from `locations_test.dart`.
    // ---------------------------------------------------------------

    @Test
    fun karachiPakistan() {
        val zone = "Asia/Karachi"
        val coordinates = Coordinates(24.8607, 67.0011)

        assertTimes(
            zone, times(zone, coordinates, 2024, 1, 15, CalculationMethodParameters.karachi()),
            "05:58", "07:19", "12:42", "15:44", "18:04", "19:24",
        )
        assertTimes(
            zone, times(zone, coordinates, 2024, 7, 15, CalculationMethodParameters.karachi()),
            "04:25", "05:52", "12:39", "16:02", "19:24", "20:51",
        )
    }

    @Test
    fun karachiIslamabadHanafi() {
        val zone = "Asia/Karachi"
        val coordinates = Coordinates(33.6844, 73.0479)
        val params = CalculationMethodParameters.karachi().copy(madhab = Madhab.HANAFI)

        assertTimes(
            zone, times(zone, coordinates, 2024, 1, 15, params),
            "05:45", "07:13", "12:18", "15:44", "17:22", "18:49",
        )
        assertTimes(
            zone, times(zone, coordinates, 2024, 7, 15, params),
            "03:28", "05:09", "12:15", "17:11", "19:19", "20:59",
        )
    }

    @Test
    fun moroccoCasablanca() {
        val zone = "Africa/Casablanca"
        val coordinates = Coordinates(33.5731, -7.5898)

        assertTimes(
            zone, times(zone, coordinates, 2024, 1, 15, CalculationMethodParameters.morocco()),
            "07:02", "08:32", "13:45", "16:26", "18:50", "20:07",
        )
        assertTimes(
            zone, times(zone, coordinates, 2024, 7, 15, CalculationMethodParameters.morocco()),
            "04:45", "06:29", "13:41", "17:20", "20:46", "22:14",
        )
    }

    @Test
    fun northAmericaNewYork() {
        val zone = "America/New_York"
        val coordinates = Coordinates(40.7128, -74.0060)

        assertTimes(
            zone, times(zone, coordinates, 2024, 1, 15, CalculationMethodParameters.northAmerica()),
            "05:58", "07:18", "12:06", "14:34", "16:53", "18:13",
        )
        assertTimes(
            zone, times(zone, coordinates, 2024, 7, 15, CalculationMethodParameters.northAmerica()),
            "04:03", "05:38", "13:03", "17:00", "20:26", "22:00",
        )
    }

    @Test
    fun singaporeJakarta() {
        val zone = "Asia/Jakarta"
        val coordinates = Coordinates(-6.2088, 106.8456)

        assertTimes(
            zone, times(zone, coordinates, 2024, 1, 15, CalculationMethodParameters.singapore()),
            "04:25", "05:49", "12:03", "15:27", "18:16", "19:31",
        )
        assertTimes(
            zone, times(zone, coordinates, 2024, 7, 15, CalculationMethodParameters.singapore()),
            "04:43", "06:05", "12:00", "15:21", "17:53", "19:07",
        )
    }

    @Test
    fun muslimWorldLeagueRiyadh() {
        val zone = "Asia/Riyadh"
        val coordinates = Coordinates(24.7136, 46.6753)

        assertTimes(
            zone,
            times(zone, coordinates, 2024, 1, 15, CalculationMethodParameters.muslimWorldLeague()),
            "05:19", "06:40", "12:03", "15:05", "17:26", "18:41",
        )
        assertTimes(
            zone,
            times(zone, coordinates, 2024, 7, 15, CalculationMethodParameters.muslimWorldLeague()),
            "03:47", "05:14", "12:00", "15:22", "18:45", "20:06",
        )
    }

    @Test
    fun seasonalVariationSanityChecks() {
        val jakarta = Coordinates(-6.2088, 106.8456)
        val jakartaWinter = times("Asia/Jakarta", jakarta, 2024, 1, 15, CalculationMethodParameters.singapore())
        val jakartaSummer = times("Asia/Jakarta", jakarta, 2024, 7, 15, CalculationMethodParameters.singapore())
        val jakartaDelta = kotlin.math.abs(
            minutesOfDay(jakartaSummer.fajr, "Asia/Jakarta") -
                minutesOfDay(jakartaWinter.fajr, "Asia/Jakarta"),
        )
        assertTrue(jakartaDelta < 30, "Jakarta Fajr varies $jakartaDelta minutes")

        val ny = Coordinates(40.7128, -74.0060)
        val nyWinter = times("America/New_York", ny, 2024, 1, 15, CalculationMethodParameters.northAmerica())
        val nySummer = times("America/New_York", ny, 2024, 7, 15, CalculationMethodParameters.northAmerica())
        val nyDelta = kotlin.math.abs(
            minutesOfDay(nySummer.maghrib, "America/New_York") -
                minutesOfDay(nyWinter.maghrib, "America/New_York"),
        )
        assertTrue(nyDelta > 180, "New York Maghrib varies $nyDelta minutes")
    }
}
