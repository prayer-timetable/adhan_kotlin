package com.prayertimetable.adhan

/** Strategy for resolving prayer times inside the polar circle. */
public enum class PolarCircleResolution {
    /**
     * Use the solar times of the closest date (within about half a year) where
     * sunrise and sunset both exist.
     */
    AQRAB_YAUM,

    /**
     * Move the latitude toward the equator in 0.5° steps until sunrise and
     * sunset can be computed for the same date.
     */
    AQRAB_BALAD,

    /** Do not resolve. Prayer times may be invalid in polar regions. The default. */
    UNRESOLVED,
}
