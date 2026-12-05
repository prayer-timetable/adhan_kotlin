package com.prayertimetable.adhan

/**
 * Latitude/longitude pair used by every calculation in this library.
 *
 * ```kotlin
 * val coordinates = Coordinates(-39.1, 12.09)
 * ```
 */
public data class Coordinates(
    public val latitude: Double,
    public val longitude: Double,
) {
    init {
        require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90" }
        require(longitude in -180.0..180.0) { "Longitude must be between -180 and 180" }
    }
}
