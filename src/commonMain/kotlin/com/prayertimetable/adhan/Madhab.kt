package com.prayertimetable.adhan

/**
 * Madhab used for the Asr prayer.
 *
 * @property shadowLength shadow multiplier: [SHAFI] begins when the shadow
 * equals the object height, [HANAFI] when it equals twice the object height.
 */
public enum class Madhab(public val shadowLength: Int) {
    /** Shafi (also Maliki, Hanbali) — shadow factor 1. */
    SHAFI(1),

    /** Hanafi — shadow factor 2. */
    HANAFI(2),
}
