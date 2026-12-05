package com.prayertimetable.adhan

/**
 * Used to bound Fajr and Isha at high latitudes where the sun does not reach
 * the required twilight angle.
 */
public enum class HighLatitudeRule {
    /** Fajr is never earlier, and Isha never later, than the middle of the night. */
    MIDDLE_OF_THE_NIGHT,

    /** Fajr never earlier than the last seventh of the night, Isha never later than the first seventh. */
    SEVENTH_OF_THE_NIGHT,

    /** Like [SEVENTH_OF_THE_NIGHT], but the fraction is `fajrAngle / 60` and `ishaAngle / 60`. */
    TWILIGHT_ANGLE,
    ;

    public companion object {
        /**
         * Above 48° latitude [SEVENTH_OF_THE_NIGHT] is recommended, because
         * twilight-based calculations become unreliable higher up; otherwise
         * [MIDDLE_OF_THE_NIGHT] is sufficient.
         */
        public fun recommended(coordinates: Coordinates): HighLatitudeRule =
            if (coordinates.latitude > 48) SEVENTH_OF_THE_NIGHT else MIDDLE_OF_THE_NIGHT
    }
}
