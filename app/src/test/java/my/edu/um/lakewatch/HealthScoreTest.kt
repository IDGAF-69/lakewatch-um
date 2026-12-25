package my.edu.um.lakewatch

import my.edu.um.lakewatch.domain.HealthScore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthScoreTest {
    @Test fun pristineWaterScores100() {
        assertEquals(100, HealthScore.compute("clear", "none", "none", "none"))
    }
    @Test fun deductionsStackAndFloorAtZero() {
        assertEquals(0, HealthScore.compute("grey", "many", "extensive", "strong", confirmedAiLabels = 9))
    }
    @Test fun aiLabelDeductionIsCapped() {
        assertEquals(85, HealthScore.compute("clear", "none", "none", "none", confirmedAiLabels = 10))
    }
    @Test fun bands() {
        assertEquals("Good", HealthScore.band(70))
        assertEquals("Moderate", HealthScore.band(40))
        assertEquals("Poor", HealthScore.band(39))
    }
    @Test fun anomalyRule() {
        assertTrue(HealthScore.isAnomaly(80, 55))   // drop >= 20
        assertTrue(HealthScore.isAnomaly(45, 38))   // enters Poor
        assertFalse(HealthScore.isAnomaly(80, 72))  // small change
    }
    @Test fun anomalyDropBoundary() {
        assertTrue(HealthScore.isAnomaly(80, 60))   // drop of exactly 20 triggers
        assertFalse(HealthScore.isAnomaly(80, 61))  // drop of 19 does not
    }
    @Test fun anomalyPoorBandBoundary() {
        assertFalse(HealthScore.isAnomaly(59, 40))  // exactly 40 is Moderate, drop 19
        assertFalse(HealthScore.isAnomaly(null, 40)) // exactly 40 is not Poor
        assertTrue(HealthScore.isAnomaly(null, 39))  // 39 is Poor
    }
    @Test fun anomalyWithNoPreviousScore() {
        assertFalse(HealthScore.isAnomaly(null, 85)) // first observation, healthy
        assertTrue(HealthScore.isAnomaly(null, 30))  // first observation already Poor
    }
}
