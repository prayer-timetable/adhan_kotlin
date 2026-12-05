package com.prayertimetable.adhan

/** Controls how prayer times are rounded when [PrayerTimes.precision] is false. */
public enum class Rounding {
    /** Round to the nearest minute (30 second boundary). This is the default. */
    NEAREST,

    /** Always round up to the next minute. */
    UP,

    /** No rounding: keep second precision. */
    NONE,
}
