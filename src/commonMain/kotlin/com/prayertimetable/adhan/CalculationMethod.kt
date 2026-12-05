package com.prayertimetable.adhan

/**
 * All calculation presets available in `adhan_dart`.
 *
 * @property displayName human readable label.
 */
public enum class CalculationMethod(public val displayName: String) {
    /** Algerian Ministry of Religious Affairs and Wakfs. Fajr 18°, Isha 17°. */
    ALGERIAN("Algerian Ministry of Religious Affairs"),

    /**
     * UAE. Fajr/Isha 18.2° with -3 min on sunrise and +3 min on Dhuhr, Asr and Maghrib.
     */
    DUBAI("Dubai"),

    /** Egyptian General Authority of Survey. Fajr 19.5°, Isha 17.5°. */
    EGYPTIAN("Egyptian General Authority of Survey"),

    /** Union des Organisations Islamiques de France (UOIF). Fajr/Isha 12°. */
    FRANCE("Union des Organisations Islamiques de France (UOIF)"),

    /** Gulf Region. Fajr 19.5°, Isha 90 minutes after Maghrib. */
    GULF_REGION("Gulf Region"),

    /** Kementerian Agama Republik Indonesia (KEMENAG). Fajr 20°, Isha 18°. */
    INDONESIAN("Indonesia (KEMENAG)"),

    /** Shia Ithna-Ashari, Leva Institute, Qum. Fajr 16°, Isha 14°, Maghrib 4°. */
    JAFARI("Jafari (Shia Ithna-Ashari)"),

    /** Ministry of Awqaf, Jordan. Fajr/Isha 18°, Maghrib +5 min. */
    JORDAN("Jordan"),

    /** University of Islamic Sciences, Karachi. Fajr/Isha 18°, Dhuhr +1 min. */
    KARACHI("University of Islamic Sciences, Karachi"),

    /** Kuwait. Fajr 18°, Isha 17.5°. */
    KUWAIT("Kuwait"),

    /** Moonsighting Committee. Fajr/Isha 18° with seasonal adjustments. */
    MOONSIGHTING_COMMITTEE("Moonsighting Committee"),

    /** Moroccan Ministry of Habous and Islamic Affairs. Fajr 19°, Isha 17°. */
    MOROCCO("Morocco"),

    /** Muslim World League. Fajr 18°, Isha 17°, Dhuhr +1 min. */
    MUSLIM_WORLD_LEAGUE("Muslim World League"),

    /** ISNA (North America). Fajr/Isha 15°, Dhuhr +1 min. */
    NORTH_AMERICA("North America (ISNA)"),

    /** Custom method, defaults to 0° angles. */
    OTHER("Other"),

    /** Comunidade Islamica de Lisboa. Fajr 18°, Isha 77 minutes after Maghrib. */
    PORTUGAL("Portugal (Islamic Community of Lisbon)"),

    /** Qatar. Fajr 18°, Isha 90 minutes after Maghrib. */
    QATAR("Qatar"),

    /** Spiritual Administration of Muslims of Russia. Fajr 16°, Isha 15°. */
    RUSSIA("Russia (Spiritual Administration of Muslims)"),

    /** Singapore. Fajr 20°, Isha 18°, Dhuhr +1 min, rounds minutes up. */
    SINGAPORE("Singapore"),

    /** Institute of Geophysics, University of Tehran. Fajr 17.7°, Isha 14°, Maghrib 4.5°. */
    TEHRAN("Tehran"),

    /** Tunisian Ministry of Religious Affairs. Fajr/Isha 18°. */
    TUNISIA("Tunisia"),

    /**
     * Diyanet (Turkey). Approximation: Fajr 18°, Isha 17°, sunrise -7 min, Dhuhr +5,
     * Asr +4, Maghrib +7. Less accurate outside Turkey.
     */
    TURKIYE("Turkiye (Diyanet)"),

    /** Umm al-Qura University, Makkah. Fajr 18.5°, Isha 90 minutes after Maghrib. */
    UMM_AL_QURA("Umm al-Qura"),
}

/** The calculation parameters for this preset. */
public val CalculationMethod.parameters: CalculationParameters
    get() = when (this) {
        CalculationMethod.ALGERIAN -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 17.0,
        )

        CalculationMethod.DUBAI -> CalculationParameters(
            method = this,
            fajrAngle = 18.2,
            ishaAngle = 18.2,
            methodAdjustments = mapOf(
                Prayer.SUNRISE to -3,
                Prayer.DHUHR to 3,
                Prayer.ASR to 3,
                Prayer.MAGHRIB to 3,
            ),
        )

        CalculationMethod.EGYPTIAN -> CalculationParameters(
            method = this,
            fajrAngle = 19.5,
            ishaAngle = 17.5,
            methodAdjustments = mapOf(Prayer.DHUHR to 1),
        )

        CalculationMethod.FRANCE -> CalculationParameters(
            method = this,
            fajrAngle = 12.0,
            ishaAngle = 12.0,
        )

        CalculationMethod.GULF_REGION -> CalculationParameters(
            method = this,
            fajrAngle = 19.5,
            ishaAngle = 0.0,
            ishaInterval = 90,
        )

        CalculationMethod.INDONESIAN -> CalculationParameters(
            method = this,
            fajrAngle = 20.0,
            ishaAngle = 18.0,
            methodAdjustments = mapOf(Prayer.DHUHR to 1),
        )

        CalculationMethod.JAFARI -> CalculationParameters(
            method = this,
            fajrAngle = 16.0,
            ishaAngle = 14.0,
            maghribAngle = 4.0,
        )

        CalculationMethod.JORDAN -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 18.0,
            methodAdjustments = mapOf(Prayer.MAGHRIB to 5),
        )

        CalculationMethod.KARACHI -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 18.0,
            methodAdjustments = mapOf(Prayer.DHUHR to 1),
        )

        CalculationMethod.KUWAIT -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 17.5,
        )

        CalculationMethod.MOONSIGHTING_COMMITTEE -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 18.0,
            methodAdjustments = mapOf(Prayer.DHUHR to 5, Prayer.MAGHRIB to 3),
        )

        CalculationMethod.MOROCCO -> CalculationParameters(
            method = this,
            fajrAngle = 19.0,
            ishaAngle = 17.0,
            methodAdjustments = mapOf(
                Prayer.SUNRISE to -3,
                Prayer.DHUHR to 5,
                Prayer.MAGHRIB to 5,
            ),
        )

        CalculationMethod.MUSLIM_WORLD_LEAGUE -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 17.0,
            methodAdjustments = mapOf(Prayer.DHUHR to 1),
        )

        CalculationMethod.NORTH_AMERICA -> CalculationParameters(
            method = this,
            fajrAngle = 15.0,
            ishaAngle = 15.0,
            methodAdjustments = mapOf(Prayer.DHUHR to 1),
        )

        CalculationMethod.OTHER -> CalculationParameters(
            method = this,
            fajrAngle = 0.0,
            ishaAngle = 0.0,
        )

        CalculationMethod.PORTUGAL -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 0.0,
            ishaInterval = 77,
            methodAdjustments = mapOf(Prayer.MAGHRIB to 3),
        )

        CalculationMethod.QATAR -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 0.0,
            ishaInterval = 90,
        )

        CalculationMethod.RUSSIA -> CalculationParameters(
            method = this,
            fajrAngle = 16.0,
            ishaAngle = 15.0,
        )

        CalculationMethod.SINGAPORE -> CalculationParameters(
            method = this,
            fajrAngle = 20.0,
            ishaAngle = 18.0,
            methodAdjustments = mapOf(Prayer.DHUHR to 1),
            rounding = Rounding.UP,
        )

        CalculationMethod.TEHRAN -> CalculationParameters(
            method = this,
            fajrAngle = 17.7,
            ishaAngle = 14.0,
            ishaInterval = 0,
            maghribAngle = 4.5,
        )

        CalculationMethod.TUNISIA -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 18.0,
        )

        CalculationMethod.TURKIYE -> CalculationParameters(
            method = this,
            fajrAngle = 18.0,
            ishaAngle = 17.0,
            methodAdjustments = mapOf(
                Prayer.SUNRISE to -7,
                Prayer.DHUHR to 5,
                Prayer.ASR to 4,
                Prayer.MAGHRIB to 7,
            ),
        )

        CalculationMethod.UMM_AL_QURA -> CalculationParameters(
            method = this,
            fajrAngle = 18.5,
            ishaAngle = 0.0,
            ishaInterval = 90,
        )
    }

/**
 * `adhan_dart`-style factory functions for every preset, kept for a
 * mechanical port of existing Dart call sites:
 *
 * ```kotlin
 * CalculationMethodParameters.muslimWorldLeague()
 * ```
 */
public object CalculationMethodParameters {
    public fun algerian(): CalculationParameters = CalculationMethod.ALGERIAN.parameters
    public fun dubai(): CalculationParameters = CalculationMethod.DUBAI.parameters
    public fun egyptian(): CalculationParameters = CalculationMethod.EGYPTIAN.parameters
    public fun france(): CalculationParameters = CalculationMethod.FRANCE.parameters
    public fun gulfRegion(): CalculationParameters = CalculationMethod.GULF_REGION.parameters
    public fun indonesian(): CalculationParameters = CalculationMethod.INDONESIAN.parameters
    public fun jafari(): CalculationParameters = CalculationMethod.JAFARI.parameters
    public fun jordan(): CalculationParameters = CalculationMethod.JORDAN.parameters
    public fun karachi(): CalculationParameters = CalculationMethod.KARACHI.parameters
    public fun kuwait(): CalculationParameters = CalculationMethod.KUWAIT.parameters
    public fun moonsightingCommittee(): CalculationParameters =
        CalculationMethod.MOONSIGHTING_COMMITTEE.parameters

    public fun morocco(): CalculationParameters = CalculationMethod.MOROCCO.parameters
    public fun muslimWorldLeague(): CalculationParameters =
        CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters

    public fun northAmerica(): CalculationParameters = CalculationMethod.NORTH_AMERICA.parameters
    public fun other(): CalculationParameters = CalculationMethod.OTHER.parameters
    public fun portugal(): CalculationParameters = CalculationMethod.PORTUGAL.parameters
    public fun qatar(): CalculationParameters = CalculationMethod.QATAR.parameters
    public fun russia(): CalculationParameters = CalculationMethod.RUSSIA.parameters
    public fun singapore(): CalculationParameters = CalculationMethod.SINGAPORE.parameters
    public fun tehran(): CalculationParameters = CalculationMethod.TEHRAN.parameters
    public fun tunisia(): CalculationParameters = CalculationMethod.TUNISIA.parameters
    public fun turkiye(): CalculationParameters = CalculationMethod.TURKIYE.parameters
    public fun ummAlQura(): CalculationParameters = CalculationMethod.UMM_AL_QURA.parameters
}
