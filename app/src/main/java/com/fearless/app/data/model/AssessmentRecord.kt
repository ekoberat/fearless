package com.fearless.app.data.model

data class AssessmentRecord(
    val phobiaType: PhobiaType,
    val baselineBpm: Int = 72,
    val peakBpm: Int = 72,
    val deltaBpm: Int = 0,
    val reactionIntensity: String = "BEKLENİYOR", // "DÜŞÜK TEPKİ", "ORTA TEPKİ", "YÜKSEK TEPKİ", "BEKLENİYOR"
    val exposuresCount: Int = 0,
    val completedLevels: Int = 0, // 0 - 4
    val currentLevel: Int = 1, // 1 - 4 (her fobi en az tetikleyenden başlayarak artar)
    val triggeredLevel: Int = 1, // Nabzın en çok tetiklendiği seviye
    val elapsedMillis: Long = 0L, // Bu fobi için harcanan test süresi
    val isCompleted: Boolean = false,
    val lastTimestamp: Long = System.currentTimeMillis()
)
