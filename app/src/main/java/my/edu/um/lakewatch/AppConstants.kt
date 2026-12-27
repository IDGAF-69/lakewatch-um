package my.edu.um.lakewatch

/**
 * Central reference for the app's shared tuning values.
 *
 * Every value below matches the value already used in the code, so adding
 * this file does not change behaviour. Call sites can be migrated to these
 * constants one by one; until then this file is the single place to check
 * what the current values are and why they were chosen.
 */
object AppConstants {

    // --- Health score bands (domain/HealthScore.kt, ui/Theme.kt) ---
    /** Score at or above this is the "Good" band (green marker). */
    const val GOOD_BAND_MIN = 70

    /** Score at or above this (but below [GOOD_BAND_MIN]) is "Moderate" (amber). Below it is "Poor" (red). */
    const val MODERATE_BAND_MIN = 40

    /** A drop of at least this many points between rounds flags an anomaly (FR6.1). */
    const val ANOMALY_DROP_POINTS = 20

    // --- AI photo labelling (domain/PhotoClassifier.kt) ---
    /**
     * Minimum ML Kit confidence for a label to be shown for confirmation.
     * Field testing showed the original 0.50 missed obvious litter, so the
     * threshold was lowered to 0.30 and labels stay unconfirmed by default.
     */
    const val AI_CONFIDENCE_THRESHOLD = 0.30f

    // --- GPS capture (domain/LocationHelper.kt) ---
    /** Give up waiting for a GPS fix after this long so the record form never hangs under tree cover. */
    const val GPS_TIMEOUT_MS = 10_000L

    // --- Map display (ui/Screens.kt) ---
    /** Initial osmdroid zoom, wide enough to show all campus points. */
    const val MAP_INITIAL_ZOOM = 15.0

    /** Initial map centre: UM campus near Tasik Varsiti. */
    const val MAP_CENTER_LATITUDE = 3.1193
    const val MAP_CENTER_LONGITUDE = 101.6573

    /**
     * Marker bitmap scale. osmdroid redraws markers at intrinsic size and
     * ignores drawable bounds, so the bitmap itself is scaled to 32%,
     * with an 18 px floor so markers stay tappable.
     */
    const val MARKER_BITMAP_SCALE = 0.32
    const val MARKER_MIN_SIZE_PX = 18
}
