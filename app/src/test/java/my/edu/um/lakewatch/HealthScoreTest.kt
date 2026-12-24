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
}
