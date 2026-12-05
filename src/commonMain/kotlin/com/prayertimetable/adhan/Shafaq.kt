package com.prayertimetable.adhan

/**
 * Shafaq is the twilight glow after sunset, used by the
 * [CalculationMethod.MOONSIGHTING_COMMITTEE] method to determine Isha.
 */
public enum class Shafaq {
    /** Combination of [AHMER] and [ABYAD]. The default and recommended value. */
    GENERAL,

    /** The red glow in the sky. Used by the Shafi, Maliki and Hanbali madhabs. */
    AHMER,

    /** The white glow in the sky. Used by the Hanafi madhab. */
    ABYAD,
}
