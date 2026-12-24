package my.edu.um.lakewatch.domain

/**
 * Visual-indicator health score (0-100). NOT a laboratory water-quality measure.
 * Formula documented in UI & database design doc, Section 5.
 */
object HealthScore {
    fun compute(
        waterColour: String, litterLevel: String, algaeLevel: String,
        odourLevel: String, confirmedAiLabels: Int = 0
    ): Int {
        var score = 100
        score -= when (waterColour) { "greenish" -> 10; "brown" -> 20; "grey" -> 25; else -> 0 }
        score -= when (litterLevel) { "few" -> 15; "many" -> 30; else -> 0 }
        score -= when (algaeLevel) { "patches" -> 10; "extensive" -> 20; else -> 0 }
        score -= when (odourLevel) { "mild" -> 10; "strong" -> 20; else -> 0 }
        score -= minOf(confirmedAiLabels * 5, 15)
        return score.coerceIn(0, 100)
    }

    fun band(score: Int): String = when {
        score >= 70 -> "Good"; score >= 40 -> "Moderate"; else -> "Poor"
    }

    /** Anomaly rule (FR6.1): drop >= 20 between rounds, or entering Poor band. */
    fun isAnomaly(previousScore: Int?, newScore: Int): Boolean =
        newScore < 40 || (previousScore != null && previousScore - newScore >= 20)
}
