package com.prayertimetable.adhan

import com.prayertimetable.adhan.internal.Astronomical
import com.prayertimetable.adhan.internal.SolarTime
import com.prayertimetable.adhan.internal.TimeComponents
import com.prayertimetable.adhan.internal.dartRound
import com.prayertimetable.adhan.internal.dayOfYear
import com.prayertimetable.adhan.internal.resolvePolarCircle
import com.prayertimetable.adhan.internal.roundedMinute
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Prayer times for one civil date at one place.
 *
 * All times are **UTC instants**; convert them for display:
 *
 * ```kotlin
 * val times = PrayerTimes(
 *     coordinates = Coordinates(53.3498, -6.2603),
 *     date = LocalDate(2026, 12, 5),
 *     calculationParameters = CalculationMethodParameters.muslimWorldLeague(),
 * )
 * val fajrLocal = times.fajr.toLocalDateTime(TimeZone.of("Europe/Dublin"))
 * ```
 *
 * Besides the five prayers this exposes [sunrise], the astronomical [sunset]
 * (before Maghrib adjustments), [ishaBefore] (yesterday's Isha) and
 * [fajrAfter] (tomorrow's Fajr) so countdowns keep working across midnight.
 *
 * @param precision `true` keeps second precision; `false` rounds each time to
 *   the minute using [CalculationParameters.rounding].
 */
public class PrayerTimes(
    public val coordinates: Coordinates,
    public val date: LocalDate,
    public val calculationParameters: CalculationParameters,
    public val precision: Boolean = false,
) {

    /** Fajr prayer time. */
    public val fajr: Instant

    /** Sunrise. */
    public val sunrise: Instant

    /** Dhuhr prayer time. */
    public val dhuhr: Instant

    /** Asr prayer time. */
    public val asr: Instant

    /** Astronomical sunset, before any Maghrib adjustment. */
    public val sunset: Instant

    /** Maghrib prayer time. */
    public val maghrib: Instant

    /** Isha prayer time. */
    public val isha: Instant

    /** Yesterday's Isha — the current prayer between midnight and Fajr. */
    public val ishaBefore: Instant

    /** Tomorrow's Fajr — the next prayer after tonight's Isha. */
    public val fajrAfter: Instant

    /** Convenience constructor for a plain calendar date. */
    public constructor(
        coordinates: Coordinates,
        year: Int,
        month: Int,
        day: Int,
        calculationParameters: CalculationParameters,
        precision: Boolean = false,
    ) : this(coordinates, LocalDate(year, month, day), calculationParameters, precision)

    /** Convenience constructor that takes the calendar date of a local date-time. */
    public constructor(
        coordinates: Coordinates,
        dateTime: LocalDateTime,
        calculationParameters: CalculationParameters,
        precision: Boolean = false,
    ) : this(coordinates, dateTime.date, calculationParameters, precision)

    init {
        val params = calculationParameters
        val dateBefore = date.minus(1, DateTimeUnit.DAY)
        val dateAfter = date.plus(1, DateTimeUnit.DAY)

        var solarTime = SolarTime(date, coordinates)
        var solarTimeBefore = SolarTime(dateBefore, coordinates)
        var solarTimeAfter = SolarTime(dateAfter, coordinates)
        var tomorrowSolarTime = SolarTime(dateAfter, coordinates)

        // Polar circle resolution: if the sun does not rise or set today, or
        // does not rise tomorrow, attempt to resolve. ishaBefore and fajrAfter
        // belong to the neighbouring days, so resolve their solar times too:
        // otherwise they keep the unresolved (weeks off) sunrise/sunset.
        val polarCircleResolver = params.polarCircleResolution
        val needsResolution = !solarTime.hasSunriseAndSunset ||
            !tomorrowSolarTime.hasSunriseAndSunset ||
            !solarTimeBefore.hasSunriseAndSunset

        if (needsResolution && polarCircleResolver != PolarCircleResolution.UNRESOLVED) {
            if (!solarTime.hasSunriseAndSunset || !tomorrowSolarTime.hasSunriseAndSunset) {
                val resolved = resolvePolarCircle(polarCircleResolver, date, coordinates)
                solarTime = resolved.solarTime
                tomorrowSolarTime = resolved.tomorrowSolarTime
                solarTimeAfter = resolved.tomorrowSolarTime
            }
            if (!solarTimeBefore.hasSunriseAndSunset) {
                solarTimeBefore =
                    resolvePolarCircle(polarCircleResolver, dateBefore, coordinates).solarTime
            }
        }

        val dhuhrTime = TimeComponents(solarTime.transit).utcInstant(date)
        val sunriseTime = TimeComponents(solarTime.sunrise).utcInstant(date)
        val sunsetTime = TimeComponents(solarTime.sunset).utcInstant(date)

        val sunriseAfterTime = TimeComponents(solarTimeAfter.sunrise).utcInstant(dateAfter)
        val sunsetBeforeTime = TimeComponents(solarTimeBefore.sunset).utcInstant(dateBefore)

        val asrTime = TimeComponents(solarTime.afternoon(params.madhab.shadowLength.toDouble()))
            .utcInstant(date)

        val tomorrowSunrise = TimeComponents(tomorrowSolarTime.sunrise).utcInstant(dateAfter)
        val night = (tomorrowSunrise - sunsetTime).inWholeSeconds

        var fajrTime = TimeComponents(solarTime.hourAngle(-1 * params.fajrAngle, false))
            .utcInstant(date)
        var fajrAfterTime = TimeComponents(solarTimeAfter.hourAngle(-1 * params.fajrAngle, false))
            .utcInstant(dateAfter)

        // Special case for the Moonsighting Committee method at or above 55°.
        if (params.method == CalculationMethod.MOONSIGHTING_COMMITTEE &&
            coordinates.latitude >= 55
        ) {
            val nightFraction = night / 7.0
            val offset = dartRound(nightFraction).toLong()
            fajrTime = sunriseTime.plus(-offset, DateTimeUnit.SECOND)
            fajrAfterTime = sunriseAfterTime.plus(-offset, DateTimeUnit.SECOND)
        }

        fun safeFajr(): Instant =
            if (params.method == CalculationMethod.MOONSIGHTING_COMMITTEE) {
                Astronomical.seasonAdjustedMorningTwilight(
                    coordinates.latitude,
                    dayOfYear(date),
                    date.year,
                    sunriseTime,
                )
            } else {
                val portion = params.nightPortions()[Prayer.FAJR] ?: 0.0
                sunriseTime.plus(
                    -dartRound(portion * night).toLong(),
                    DateTimeUnit.SECOND,
                )
            }

        val boundedFajr = safeFajr()
        if (boundedFajr > fajrTime) fajrTime = boundedFajr

        fun safeFajrAfter(): Instant =
            if (params.method == CalculationMethod.MOONSIGHTING_COMMITTEE) {
                Astronomical.seasonAdjustedMorningTwilight(
                    coordinates.latitude,
                    dayOfYear(dateAfter),
                    dateAfter.year,
                    sunriseAfterTime,
                )
            } else {
                val portion = params.nightPortions()[Prayer.FAJR] ?: 0.0
                sunriseAfterTime.plus(
                    -dartRound(portion * night).toLong(),
                    DateTimeUnit.SECOND,
                )
            }

        val boundedFajrAfter = safeFajrAfter()
        if (boundedFajrAfter > fajrAfterTime) fajrAfterTime = boundedFajrAfter

        var ishaTime: Instant
        var ishaBeforeTime: Instant

        if (params.ishaInterval > 0) {
            val intervalSeconds = params.ishaInterval * 60L
            ishaTime = sunsetTime.plus(intervalSeconds, DateTimeUnit.SECOND)
            ishaBeforeTime = sunsetBeforeTime.plus(intervalSeconds, DateTimeUnit.SECOND)
        } else {
            ishaTime = TimeComponents(solarTime.hourAngle(-1 * params.ishaAngle, true))
                .utcInstant(date)
            ishaBeforeTime = TimeComponents(solarTimeBefore.hourAngle(-1 * params.ishaAngle, true))
                .utcInstant(dateBefore)

            // Special case for the Moonsighting Committee method at or above 55°.
            if (params.method == CalculationMethod.MOONSIGHTING_COMMITTEE &&
                coordinates.latitude >= 55
            ) {
                val nightFraction = night / 7.0
                val offset = dartRound(nightFraction).toLong()
                ishaTime = sunsetTime.plus(offset, DateTimeUnit.SECOND)
                ishaBeforeTime = sunsetBeforeTime.plus(offset, DateTimeUnit.SECOND)
            }

            fun safeIsha(): Instant =
                if (params.method == CalculationMethod.MOONSIGHTING_COMMITTEE) {
                    Astronomical.seasonAdjustedEveningTwilight(
                        coordinates.latitude,
                        dayOfYear(date),
                        date.year,
                        sunsetTime,
                        params.shafaq,
                    )
                } else {
                    val portion = params.nightPortions()[Prayer.ISHA] ?: 0.0
                    sunsetTime.plus(dartRound(portion * night).toLong(), DateTimeUnit.SECOND)
                }

            // Yesterday's Isha is bounded from yesterday's sunset, over last night.
            fun safeIshaBefore(): Instant =
                if (params.method == CalculationMethod.MOONSIGHTING_COMMITTEE) {
                    Astronomical.seasonAdjustedEveningTwilight(
                        coordinates.latitude,
                        dayOfYear(dateBefore),
                        dateBefore.year,
                        sunsetBeforeTime,
                        params.shafaq,
                    )
                } else {
                    val portion = params.nightPortions()[Prayer.ISHA] ?: 0.0
                    val lastNight = (sunriseTime - sunsetBeforeTime).inWholeSeconds
                    sunsetBeforeTime.plus(
                        dartRound(portion * lastNight).toLong(),
                        DateTimeUnit.SECOND,
                    )
                }

            val boundedIsha = safeIsha()
            if (boundedIsha < ishaTime) ishaTime = boundedIsha

            val boundedIshaBefore = safeIshaBefore()
            if (boundedIshaBefore < ishaBeforeTime) ishaBeforeTime = boundedIshaBefore
        }

        var maghribTime = sunsetTime
        params.maghribAngle?.let { maghribAngle ->
            val angleBasedMaghrib =
                TimeComponents(solarTime.hourAngle(-1 * maghribAngle, true)).utcInstant(date)
            if (sunsetTime < angleBasedMaghrib && ishaTime > angleBasedMaghrib) {
                maghribTime = angleBasedMaghrib
            }
        }

        fun adjustmentFor(prayer: Prayer): Int =
            (params.adjustments[prayer] ?: 0) + (params.methodAdjustments[prayer] ?: 0)

        val rounding = if (precision) Rounding.NONE else params.rounding

        fun addMinutes(instant: Instant, minutes: Int): Instant =
            instant.plus(minutes * 60L, DateTimeUnit.SECOND)

        fajr = roundedMinute(
            addMinutes(fajrTime, adjustmentFor(Prayer.FAJR)),
            precision = false,
            rounding = rounding,
        )
        sunrise = roundedMinute(
            addMinutes(sunriseTime, adjustmentFor(Prayer.SUNRISE)),
            precision = false,
            rounding = rounding,
        )
        dhuhr = roundedMinute(
            addMinutes(dhuhrTime, adjustmentFor(Prayer.DHUHR)),
            precision = false,
            rounding = rounding,
        )
        asr = roundedMinute(
            addMinutes(asrTime, adjustmentFor(Prayer.ASR)),
            precision = false,
            rounding = rounding,
        )
        sunset = roundedMinute(sunsetTime, precision = false, rounding = rounding)
        maghrib = roundedMinute(
            addMinutes(maghribTime, adjustmentFor(Prayer.MAGHRIB)),
            precision = false,
            rounding = rounding,
        )
        isha = roundedMinute(
            addMinutes(ishaTime, adjustmentFor(Prayer.ISHA)),
            precision = false,
            rounding = rounding,
        )
        fajrAfter = roundedMinute(
            addMinutes(fajrAfterTime, adjustmentFor(Prayer.FAJR)),
            precision = false,
            rounding = rounding,
        )
        ishaBefore = roundedMinute(
            addMinutes(ishaBeforeTime, adjustmentFor(Prayer.ISHA)),
            precision = false,
            rounding = rounding,
        )
    }

    /**
     * The prayer in progress at [at] (defaults to now).
     *
     * Before Fajr this is [Prayer.ISHA_BEFORE] — yesterday's Isha — matching
     * `adhan_dart`, which never returns null.
     */
    public fun currentPrayer(at: Instant = Clock.System.now()): Prayer = when {
        at > isha -> Prayer.ISHA
        at > maghrib -> Prayer.MAGHRIB
        at > asr -> Prayer.ASR
        at > dhuhr -> Prayer.DHUHR
        at > sunrise -> Prayer.SUNRISE
        at > fajr -> Prayer.FAJR
        else -> Prayer.ISHA_BEFORE
    }

    /**
     * The next prayer after [at] (defaults to now).
     *
     * After Isha this is [Prayer.FAJR_AFTER] — tomorrow's Fajr.
     */
    public fun nextPrayer(at: Instant = Clock.System.now()): Prayer = when {
        at > isha -> Prayer.FAJR_AFTER
        at > maghrib -> Prayer.ISHA
        at > asr -> Prayer.MAGHRIB
        at > dhuhr -> Prayer.ASR
        at > sunrise -> Prayer.DHUHR
        at > fajr -> Prayer.SUNRISE
        else -> Prayer.FAJR
    }

    /** The time of [prayer]. */
    public fun timeForPrayer(prayer: Prayer): Instant = when (prayer) {
        Prayer.FAJR -> fajr
        Prayer.SUNRISE -> sunrise
        Prayer.DHUHR -> dhuhr
        Prayer.ASR -> asr
        Prayer.MAGHRIB -> maghrib
        Prayer.ISHA -> isha
        Prayer.ISHA_BEFORE -> ishaBefore
        Prayer.FAJR_AFTER -> fajrAfter
    }

    override fun toString(): String =
        "PrayerTimes(fajr: $fajr, sunrise: $sunrise, dhuhr: $dhuhr, " +
            "asr: $asr, sunset: $sunset, maghrib: $maghrib, isha: $isha)"
}
