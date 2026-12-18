package com.fearless.app.data.model

import java.util.UUID

data class ExposureSession(
    val id: String = UUID.randomUUID().toString(),
    val phobiaType: PhobiaType,
    val levelNumber: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int,
    val baselineBpm: Int,
    val peakBpm: Int,
    val finalBpm: Int,
    val fearScore: Int, // 0 to 10
    val isCompleted: Boolean = true,
    val isOverlayTriggered: Boolean = false,
    val userRequestedStop: Boolean = false,
    val notes: String = ""
) {
    val deltaBpm: Int
        get() = peakBpm - baselineBpm
}
