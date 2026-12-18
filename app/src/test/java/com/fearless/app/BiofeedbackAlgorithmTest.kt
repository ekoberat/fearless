package com.fearless.app

import com.fearless.app.data.model.ExposureSession
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.data.repository.PhobiaSeedData
import com.fearless.app.engine.ExposureEngine
import com.fearless.app.engine.FearlessAdaptiveDefaults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BiofeedbackAlgorithmTest {

    @Test
    fun `heart rate stabilization detects delta within 6 bpm threshold`() {
        assertTrue(ExposureEngine.isHeartRateStabilized(baselineBpm = 72, currentBpm = 76))
        assertTrue(ExposureEngine.isHeartRateStabilized(baselineBpm = 72, currentBpm = 78))
        assertFalse(ExposureEngine.isHeartRateStabilized(baselineBpm = 72, currentBpm = 84))
        assertFalse(ExposureEngine.isHeartRateStabilized(baselineBpm = 72, currentBpm = 95))
    }

    @Test
    fun `48 hour assessment quota divides evenly by phobia count`() {
        val count = PhobiaType.values().size
        assertEquals(9, count)
        val perPhobiaMs = FearlessAdaptiveDefaults.getPerPhobiaAssessmentMillis(count)
        // 48h / 9 = 5h 20m = 320 min = 19,200,000 ms
        assertEquals(19_200_000L, perPhobiaMs)
    }

    @Test
    fun `suds score 0-4 allows level advancement while 7-10 prevents advancement`() {
        val spiderPhobia = PhobiaSeedData.getDefaultPhobias().first { it.type == PhobiaType.SPIDER }
            .copy(currentLevel = 2)

        val calmSession = ExposureSession(
            phobiaType = PhobiaType.SPIDER,
            levelNumber = 2,
            durationSeconds = 90,
            baselineBpm = 72,
            peakBpm = 77,
            finalBpm = 73,
            fearScore = 3,
            isCompleted = true
        )
        val calmAdvice = ExposureEngine.evaluateSession(spiderPhobia, calmSession, emptyList())
        assertTrue(calmAdvice.canAdvanceLevel)
        assertEquals(3, calmAdvice.suggestedLevel)

        val scaredSession = calmSession.copy(fearScore = 6, peakBpm = 88)
        val scaredAdvice = ExposureEngine.evaluateSession(spiderPhobia, scaredSession, emptyList())
        assertFalse(scaredAdvice.canAdvanceLevel)
        assertEquals(2, scaredAdvice.suggestedLevel)

        val highPhobiaSession = calmSession.copy(fearScore = 9, peakBpm = 104)
        val highAdvice = ExposureEngine.evaluateSession(spiderPhobia, highPhobiaSession, emptyList())
        assertFalse(highAdvice.canAdvanceLevel)
        assertEquals(1, highAdvice.suggestedLevel)
    }

    @Test
    fun `all 9 phobias have both Turkish and English names`() {
        PhobiaType.values().forEach { type ->
            assertTrue(type.displayName(isEn = false).isNotBlank())
            assertTrue(type.displayName(isEn = true).isNotBlank())
        }
    }
}
