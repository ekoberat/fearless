package com.fearless.app

import com.fearless.app.data.model.ExposureSession
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.data.repository.PhobiaSeedData
import com.fearless.app.engine.ChangeTrend
import com.fearless.app.engine.ProgressAiEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressAiEngineTest {

    @Test
    fun `empty sessions returns insufficient data report`() {
        val report = ProgressAiEngine.analyze(
            sessions = emptyList(),
            phobias = PhobiaSeedData.getDefaultPhobias(),
            isEn = false
        )
        assertEquals(ChangeTrend.INSUFFICIENT_DATA, report.overallTrend)
        assertEquals(0, report.adaptationScore)
        assertEquals(0, report.totalAnalyzedSessions)
        assertTrue(report.recommendations.isNotEmpty())
    }

    @Test
    fun `decreasing fear and heart rate spike produces significant improvement`() {
        val baseTime = 1_700_000_000_000L
        val sessions = listOf(
            ExposureSession(
                phobiaType = PhobiaType.SPIDER,
                levelNumber = 1,
                timestamp = baseTime,
                durationSeconds = 90,
                baselineBpm = 72,
                peakBpm = 104,
                finalBpm = 90,
                fearScore = 8
            ),
            ExposureSession(
                phobiaType = PhobiaType.SPIDER,
                levelNumber = 2,
                timestamp = baseTime + 10_000L,
                durationSeconds = 90,
                baselineBpm = 72,
                peakBpm = 94,
                finalBpm = 78,
                fearScore = 6
            ),
            ExposureSession(
                phobiaType = PhobiaType.SPIDER,
                levelNumber = 2,
                timestamp = baseTime + 20_000L,
                durationSeconds = 90,
                baselineBpm = 70,
                peakBpm = 84,
                finalBpm = 72,
                fearScore = 4
            ),
            ExposureSession(
                phobiaType = PhobiaType.SPIDER,
                levelNumber = 3,
                timestamp = baseTime + 30_000L,
                durationSeconds = 90,
                baselineBpm = 70,
                peakBpm = 78,
                finalBpm = 71,
                fearScore = 2
            )
        )

        val phobias = PhobiaSeedData.getDefaultPhobias().map {
            if (it.type == PhobiaType.SPIDER) it.copy(isSelected = true, currentLevel = 3, progressPercent = 60)
            else it.copy(isSelected = false)
        }

        val report = ProgressAiEngine.analyze(
            sessions = sessions,
            phobias = phobias,
            isEn = false
        )

        assertEquals(ChangeTrend.SIGNIFICANT_IMPROVEMENT, report.overallTrend)
        assertTrue(report.fearScoreChange < -3.0)
        assertTrue(report.deltaBpmChange < -10.0)
        assertTrue(report.adaptationScore >= 70)
        assertTrue(report.recoveryEfficiencyPercent >= 60)
        assertEquals(1, report.phobiaInsights.size)
        assertEquals(ChangeTrend.SIGNIFICANT_IMPROVEMENT, report.phobiaInsights.first().trend)
    }

    @Test
    fun `increasing fear and user stops trigger elevated sensitivity and pacing advice`() {
        val baseTime = 1_700_000_000_000L
        val sessions = listOf(
            ExposureSession(
                phobiaType = PhobiaType.HEIGHTS,
                levelNumber = 1,
                timestamp = baseTime,
                durationSeconds = 60,
                baselineBpm = 74,
                peakBpm = 84,
                finalBpm = 80,
                fearScore = 4
            ),
            ExposureSession(
                phobiaType = PhobiaType.HEIGHTS,
                levelNumber = 2,
                timestamp = baseTime + 10_000L,
                durationSeconds = 40,
                baselineBpm = 74,
                peakBpm = 102,
                finalBpm = 98,
                fearScore = 8,
                userRequestedStop = true
            ),
            ExposureSession(
                phobiaType = PhobiaType.HEIGHTS,
                levelNumber = 2,
                timestamp = baseTime + 20_000L,
                durationSeconds = 35,
                baselineBpm = 75,
                peakBpm = 108,
                finalBpm = 104,
                fearScore = 9,
                userRequestedStop = true
            )
        )

        val reportEn = ProgressAiEngine.analyze(
            sessions = sessions,
            phobias = PhobiaSeedData.getDefaultPhobias(),
            isEn = true
        )

        assertEquals(ChangeTrend.ELEVATED_SENSITIVITY, reportEn.overallTrend)
        assertTrue(reportEn.recommendations.any { it.title.contains("Pacing", ignoreCase = true) })
    }

    @Test
    fun `linear regression slope computes expected negative trend`() {
        val slope = ProgressAiEngine.linearRegressionSlope(listOf(8.0, 6.0, 4.0, 2.0))
        assertEquals(-2.0, slope, 0.001)
    }
}
