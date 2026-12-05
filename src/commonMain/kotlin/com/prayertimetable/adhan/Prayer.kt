package com.prayertimetable.adhan

/**
 * Every time this library can compute.
 *
 * * five obligatory prayers — [FAJR], [DHUHR], [ASR], [MAGHRIB], [ISHA]
 * * [SUNRISE]
 * * [ISHA_BEFORE] — yesterday's Isha (the current prayer between midnight and Fajr)
 * * [FAJR_AFTER] — tomorrow's Fajr (the next prayer after tonight's Isha)
 */
public enum class Prayer(public val displayName: String) {
    FAJR("Fajr"),
    SUNRISE("Sunrise"),
    DHUHR("Dhuhr"),
    ASR("Asr"),
    MAGHRIB("Maghrib"),
    ISHA("Isha"),
    ISHA_BEFORE("Isha"),
    FAJR_AFTER("Fajr"),
}
