package com.prayertimetable.adhan

/**
 * Everything that shapes a prayer time calculation beyond the date and place.
 *
 * Parameters are immutable: use [copy] to derive a modified preset, exactly as
 * `params.madhab = …` mutated the Dart object.
 *
 * ```kotlin
 * val params = CalculationMethodParameters.muslimWorldLeague().copy(
 *     madhab = Madhab.HANAFI,
 *     adjustments = mapOf(Prayer.FAJR to 2),
 * )
 * ```
 *
 * @property ishaInterval minutes after Maghrib (0 = compute Isha from [ishaAngle]).
 * @property maghribAngle optional angle-based Maghrib, used by Jafari and Tehran.
 * @property adjustments per-prayer manual offsets in minutes.
 * @property methodAdjustments per-prayer offsets defined by the preset itself.
 */
public data class CalculationParameters(
    public val method: CalculationMethod,
    public val fajrAngle: Double,
    public val ishaAngle: Double,
    public val ishaInterval: Int = 0,
    public val maghribAngle: Double? = null,
    public val madhab: Madhab = Madhab.SHAFI,
    public val shafaq: Shafaq = Shafaq.GENERAL,
    public val rounding: Rounding = Rounding.NEAREST,
    public val polarCircleResolution: PolarCircleResolution = PolarCircleResolution.UNRESOLVED,
    public val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_THE_NIGHT,
    public val adjustments: Map<Prayer, Int> = ZERO_ADJUSTMENTS,
    public val methodAdjustments: Map<Prayer, Int> = ZERO_ADJUSTMENTS,
) {

    /** Fraction of the night used to bound Fajr and Isha at high latitudes. */
    public fun nightPortions(): Map<Prayer, Double> = when (highLatitudeRule) {
        HighLatitudeRule.MIDDLE_OF_THE_NIGHT ->
            mapOf(Prayer.FAJR to 1.0 / 2.0, Prayer.ISHA to 1.0 / 2.0)

        HighLatitudeRule.SEVENTH_OF_THE_NIGHT ->
            mapOf(Prayer.FAJR to 1.0 / 7.0, Prayer.ISHA to 1.0 / 7.0)

        HighLatitudeRule.TWILIGHT_ANGLE ->
            mapOf(Prayer.FAJR to fajrAngle / 60.0, Prayer.ISHA to ishaAngle / 60.0)
    }

    override fun toString(): String =
        "CalculationParameters(method: $method, fajrAngle: $fajrAngle, " +
            "ishaAngle: $ishaAngle, ishaInterval: $ishaInterval, " +
            "maghribAngle: $maghribAngle, madhab: $madhab)"

    public companion object {
        private val ZERO_ADJUSTMENTS: Map<Prayer, Int> = mapOf(
            Prayer.FAJR to 0,
            Prayer.SUNRISE to 0,
            Prayer.DHUHR to 0,
            Prayer.ASR to 0,
            Prayer.MAGHRIB to 0,
            Prayer.ISHA to 0,
        )
    }
}
