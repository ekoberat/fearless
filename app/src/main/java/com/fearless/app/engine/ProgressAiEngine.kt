package com.fearless.app.engine

import com.fearless.app.data.model.AssessmentRecord
import com.fearless.app.data.model.ExposureSession
import com.fearless.app.data.model.Phobia
import com.fearless.app.data.model.PhobiaType
import kotlin.math.abs
import kotlin.math.roundToInt

enum class ChangeTrend {
    SIGNIFICANT_IMPROVEMENT,
    STEADY_PROGRESS,
    STABLE_PLATEAU,
    ELEVATED_SENSITIVITY,
    INSUFFICIENT_DATA
}

enum class InsightSeverity {
    POSITIVE,
    NEUTRAL,
    ATTENTION
}

data class AiInsightItem(
    val title: String,
    val description: String,
    val severity: InsightSeverity
)

data class PhobiaChangeInsight(
    val phobiaType: PhobiaType,
    val phobiaName: String,
    val sessionCount: Int,
    val initialFearScore: Int,
    val latestFearScore: Int,
    val fearChange: Int, // negative = improved
    val initialDeltaBpm: Int,
    val latestDeltaBpm: Int,
    val bpmDeltaChange: Int, // negative = improved
    val currentLevel: Int,
    val trend: ChangeTrend,
    val summary: String
)

data class ProgressAiReport(
    val adaptationScore: Int, // 0 - 100
    val overallTrend: ChangeTrend,
    val trendLabel: String,
    val headline: String,
    val executiveSummary: String,
    val totalAnalyzedSessions: Int,
    val fearScoreChange: Double, // recent avg - early avg (negative = improvement)
    val deltaBpmChange: Double,  // recent avg - early avg (negative = improvement)
    val recoveryEfficiencyPercent: Int, // how well HR returns to baseline by session end
    val phobiaInsights: List<PhobiaChangeInsight>,
    val recommendations: List<AiInsightItem>
)

/**
 * Çevrimdışı AI Değişim ve İlerleme Analiz Motoru.
 * Kullanıcının maruziyet oturumlarındaki SUDS korku puanı, nabız tepkisi (ΔBPM),
 * toparlanma hızı ve seviye ilerlemesini doğrusal regresyon ve pencere karşılaştırması
 * yöntemleriyle analiz ederek kişiselleştirilmiş içgörüler üretir.
 */
object ProgressAiEngine {

    fun analyze(
        sessions: List<ExposureSession>,
        phobias: List<Phobia>,
        assessmentRecords: List<AssessmentRecord> = emptyList(),
        isEn: Boolean = false
    ): ProgressAiReport {
        if (sessions.isEmpty()) {
            return buildEmptyReport(isEn)
        }

        val sorted = sessions.sortedBy { it.timestamp }
        val n = sorted.size

        // Regresyon eğimleri (oturum sırasına göre değişim hızı)
        val fearSlope = linearRegressionSlope(sorted.map { it.fearScore.toDouble() })
        val bpmDeltaSlope = linearRegressionSlope(sorted.map { it.deltaBpm.toDouble() })

        // Erken dönem vs. son dönem pencere karşılaştırması
        val windowSize = (n / 2).coerceIn(1, 5)
        val earlyWindow = sorted.take(windowSize)
        val recentWindow = sorted.takeLast(windowSize)

        val earlyFearAvg = earlyWindow.map { it.fearScore }.average()
        val recentFearAvg = recentWindow.map { it.fearScore }.average()
        val fearChange = if (n >= 2) recentFearAvg - earlyFearAvg else 0.0

        val earlyBpmAvg = earlyWindow.map { it.deltaBpm }.average()
        val recentBpmAvg = recentWindow.map { it.deltaBpm }.average()
        val bpmChange = if (n >= 2) recentBpmAvg - earlyBpmAvg else 0.0

        // Nabız toparlanma verimliliği: (peak - final) / (peak - baseline)
        val recoveryRatios = sorted.mapNotNull { s ->
            val spike = s.peakBpm - s.baselineBpm
            if (spike > 0) {
                val recovered = (s.peakBpm - s.finalBpm).coerceIn(0, spike)
                recovered.toDouble() / spike.toDouble()
            } else {
                null
            }
        }
        val recoveryEfficiency = if (recoveryRatios.isNotEmpty()) {
            (recoveryRatios.average() * 100.0).roundToInt().coerceIn(0, 100)
        } else {
            100
        }

        // Genel trend belirleme
        val overallTrend = classifyOverallTrend(
            sessionCount = n,
            fearChange = fearChange,
            bpmChange = bpmChange,
            fearSlope = fearSlope,
            bpmDeltaSlope = bpmDeltaSlope,
            recentFearAvg = recentFearAvg
        )

        // Bileşik Adaptasyon Skoru (0 - 100)
        val adaptationScore = computeAdaptationScore(
            sessions = sorted,
            phobias = phobias,
            fearChange = fearChange,
            bpmChange = bpmChange,
            recoveryEfficiency = recoveryEfficiency
        )

        // Fobi bazlı değişim analizleri
        val phobiaInsights = buildPhobiaInsights(sorted, phobias, isEn)

        // Kişiselleştirilmiş AI önerileri ve örüntü tespiti
        val recommendations = buildRecommendations(
            sorted = sorted,
            phobias = phobias,
            assessmentRecords = assessmentRecords,
            fearChange = fearChange,
            bpmChange = bpmChange,
            recoveryEfficiency = recoveryEfficiency,
            phobiaInsights = phobiaInsights,
            isEn = isEn
        )

        val trendLabel = formatTrendLabel(overallTrend, isEn)
        val headline = buildHeadline(overallTrend, fearChange, bpmChange, isEn)
        val executiveSummary = buildExecutiveSummary(
            n = n,
            overallTrend = overallTrend,
            fearChange = fearChange,
            bpmChange = bpmChange,
            recoveryEfficiency = recoveryEfficiency,
            recentFearAvg = recentFearAvg,
            isEn = isEn
        )

        return ProgressAiReport(
            adaptationScore = adaptationScore,
            overallTrend = overallTrend,
            trendLabel = trendLabel,
            headline = headline,
            executiveSummary = executiveSummary,
            totalAnalyzedSessions = n,
            fearScoreChange = fearChange,
            deltaBpmChange = bpmChange,
            recoveryEfficiencyPercent = recoveryEfficiency,
            phobiaInsights = phobiaInsights,
            recommendations = recommendations
        )
    }

    /**
     * En küçük kareler yöntemiyle (OLS) doğrusal regresyon eğimini hesaplar.
     * Negatif eğim = zamanla düşüş (korku veya nabız tepkisinde iyileşme).
     */
    internal fun linearRegressionSlope(values: List<Double>): Double {
        val n = values.size
        if (n < 2) return 0.0
        val xMean = (n - 1) / 2.0
        val yMean = values.average()
        var numerator = 0.0
        var denominator = 0.0
        for (i in values.indices) {
            val dx = i - xMean
            numerator += dx * (values[i] - yMean)
            denominator += dx * dx
        }
        return if (denominator == 0.0) 0.0 else numerator / denominator
    }

    private fun classifyOverallTrend(
        sessionCount: Int,
        fearChange: Double,
        bpmChange: Double,
        fearSlope: Double,
        bpmDeltaSlope: Double,
        recentFearAvg: Double
    ): ChangeTrend {
        if (sessionCount < 2) return ChangeTrend.INSUFFICIENT_DATA

        val combinedImprovement = (-fearChange * 1.2) + (-bpmChange / 5.0)
        val slopeImprovement = (-fearSlope * 2.0) + (-bpmDeltaSlope / 4.0)

        return when {
            (combinedImprovement >= 2.0 || slopeImprovement >= 1.2) && recentFearAvg <= 5.5 ->
                ChangeTrend.SIGNIFICANT_IMPROVEMENT
            combinedImprovement >= 0.5 || slopeImprovement >= 0.25 || recentFearAvg <= 3.5 ->
                ChangeTrend.STEADY_PROGRESS
            fearChange >= 1.5 || bpmChange >= 8.0 || recentFearAvg >= 7.5 ->
                ChangeTrend.ELEVATED_SENSITIVITY
            else ->
                ChangeTrend.STABLE_PLATEAU
        }
    }

    private fun computeAdaptationScore(
        sessions: List<ExposureSession>,
        phobias: List<Phobia>,
        fearChange: Double,
        bpmChange: Double,
        recoveryEfficiency: Int
    ): Int {
        val recentFear = sessions.takeLast(3).map { it.fearScore }.average()
        // 0 korku -> 40 puan, 10 korku -> 0 puan
        val calmScore = ((10.0 - recentFear).coerceIn(0.0, 10.0) / 10.0) * 40.0

        // İyileşme bonusu (korku ve nabız düşüşü) -> maks 25 puan
        val fearDropBonus = (-fearChange).coerceIn(-2.0, 4.0) * 3.5
        val bpmDropBonus = (-bpmChange).coerceIn(-10.0, 15.0) * 0.7
        val trendScore = (12.5 + fearDropBonus + bpmDropBonus).coerceIn(0.0, 25.0)

        // Nabız toparlanma verimliliği -> maks 20 puan
        val recoveryScore = (recoveryEfficiency / 100.0) * 20.0

        // Seviye ilerlemesi & tamamlama -> maks 15 puan
        val selectedPhobias = phobias.filter { it.isSelected }
        val avgProgress = if (selectedPhobias.isNotEmpty()) {
            selectedPhobias.map { it.progressPercent }.average() / 100.0
        } else {
            sessions.count { it.isCompleted }.toDouble() / sessions.size.coerceAtLeast(1)
        }
        val levelScore = avgProgress * 15.0

        return (calmScore + trendScore + recoveryScore + levelScore).roundToInt().coerceIn(5, 100)
    }

    private fun buildPhobiaInsights(
        sorted: List<ExposureSession>,
        phobias: List<Phobia>,
        isEn: Boolean
    ): List<PhobiaChangeInsight> {
        return sorted.groupBy { it.phobiaType }.map { (type, list) ->
            val first = list.first()
            val last = list.last()
            val fearChange = last.fearScore - first.fearScore
            val bpmDeltaChange = last.deltaBpm - first.deltaBpm
            val phobiaObj = phobias.find { it.type == type }
            val currentLevel = phobiaObj?.currentLevel ?: last.levelNumber
            val name = type.displayName(isEn)

            val trend = when {
                list.size < 2 -> ChangeTrend.INSUFFICIENT_DATA
                fearChange <= -2 || bpmDeltaChange <= -6 -> ChangeTrend.SIGNIFICANT_IMPROVEMENT
                fearChange < 0 || bpmDeltaChange < 0 || last.fearScore <= 3 -> ChangeTrend.STEADY_PROGRESS
                fearChange >= 2 || bpmDeltaChange >= 8 -> ChangeTrend.ELEVATED_SENSITIVITY
                else -> ChangeTrend.STABLE_PLATEAU
            }

            val summary = when (trend) {
                ChangeTrend.INSUFFICIENT_DATA ->
                    if (isEn) "1 session recorded (SUDS ${last.fearScore}/10, +${last.deltaBpm} BPM). Complete another session to track change."
                    else "1 oturum kaydedildi (Korku ${last.fearScore}/10, +${last.deltaBpm} BPM). Değişim analizi için 1 oturum daha gerekli."
                ChangeTrend.SIGNIFICANT_IMPROVEMENT ->
                    if (isEn) "Strong habituation: SUDS shifted by ${formatSigned(fearChange)} and HR spike by ${formatSigned(bpmDeltaChange)} BPM."
                    else "Güçlü alışma tepkisi: Korku puanı ${formatSigned(fearChange)}, nabız sıçraması ${formatSigned(bpmDeltaChange)} BPM değişti."
                ChangeTrend.STEADY_PROGRESS ->
                    if (isEn) "Consistent adaptation across ${list.size} sessions at level $currentLevel."
                    else "${list.size} oturum boyunca Seviye $currentLevel düzeyinde dengeli adaptasyon."
                ChangeTrend.ELEVATED_SENSITIVITY ->
                    if (isEn) "Heightened arousal recently (${formatSigned(fearChange)} SUDS). Consider repeating a calmer level."
                    else "Son oturumda hassasiyet artışı (${formatSigned(fearChange)} korku). Daha sakin bir seviyeyi tekrarlamak faydalı olabilir."
                ChangeTrend.STABLE_PLATEAU ->
                    if (isEn) "Stable response around ${last.fearScore}/10 SUDS. Ready for gradual challenge when comfortable."
                    else "Tepkiler ${last.fearScore}/10 korku civarında dengeli seyrediyor."
            }

            PhobiaChangeInsight(
                phobiaType = type,
                phobiaName = name,
                sessionCount = list.size,
                initialFearScore = first.fearScore,
                latestFearScore = last.fearScore,
                fearChange = fearChange,
                initialDeltaBpm = first.deltaBpm,
                latestDeltaBpm = last.deltaBpm,
                bpmDeltaChange = bpmDeltaChange,
                currentLevel = currentLevel,
                trend = trend,
                summary = summary
            )
        }.sortedByDescending { it.sessionCount }
    }

    private fun buildRecommendations(
        sorted: List<ExposureSession>,
        phobias: List<Phobia>,
        assessmentRecords: List<AssessmentRecord>,
        fearChange: Double,
        bpmChange: Double,
        recoveryEfficiency: Int,
        phobiaInsights: List<PhobiaChangeInsight>,
        isEn: Boolean
    ): List<AiInsightItem> {
        val items = mutableListOf<AiInsightItem>()

        // 1. Zihin-Beden Ayrışması (Fizyolojik vs Subjektif)
        if (sorted.size >= 2) {
            if (bpmChange <= -4.0 && fearChange > -0.5) {
                items.add(
                    AiInsightItem(
                        title = if (isEn) "Body Adapting Faster Than Mind" else "Bedenin Zihinden Hızlı Alışıyor",
                        description = if (isEn)
                            "Your heart rate spike dropped by ${abs(bpmChange).roundToInt()} BPM even though your SUDS rating stayed similar. Your autonomic nervous system is already desensitizing."
                        else
                            "Korku puanın benzer kalsa da nabız sıçraman ${abs(bpmChange).roundToInt()} BPM azaldı. Otonom sinir sistemin uyarana alışmaya başlamış.",
                        severity = InsightSeverity.POSITIVE
                    )
                )
            } else if (fearChange <= -1.5 && bpmChange > 4.0) {
                items.add(
                    AiInsightItem(
                        title = if (isEn) "Hidden Autonomic Arousal" else "Sessiz Fizyolojik Uyarılma",
                        description = if (isEn)
                            "You feel calmer (SUDS down), yet your heart rate still spikes. Pair your next session with 4-4-4 box breathing."
                        else
                            "Kendini daha sakin hissetsen de nabzın hâlâ yükseliyor. Bir sonraki oturumda 4-4-4 nefes egzersizi ile ilerlemen önerilir.",
                        severity = InsightSeverity.ATTENTION
                    )
                )
            }
        }

        // 2. Nabız Toparlanma Verimliliği
        if (recoveryEfficiency >= 70) {
            items.add(
                AiInsightItem(
                    title = if (isEn) "Strong Autonomic Recovery ($recoveryEfficiency%)" else "Güçlü Nabız Toparlanması (%$recoveryEfficiency)",
                    description = if (isEn)
                        "Your heart rate reliably returns toward baseline before sessions end, indicating healthy parasympathetic regulation."
                    else
                        "Oturum bitmeden nabzın dinlenme seviyesine hızla dönüyor; bu sağlıklı bir parasempatik denge işaretidir.",
                    severity = InsightSeverity.POSITIVE
                )
            )
        } else if (recoveryEfficiency < 40 && sorted.size >= 2) {
            items.add(
                AiInsightItem(
                    title = if (isEn) "Extended Cool-Down Recommended" else "Toparlanma Süresini Uzat",
                    description = if (isEn)
                        "Heart rate recovery before session end is $recoveryEfficiency%. Wait an extra 15–20 seconds after stimulus ends before rating."
                    else
                        "Oturum sonundaki nabız toparlanma oranı %$recoveryEfficiency. Uyaran bittikten sonra puanlamadan önce 15–20 sn sakinleşmeyi bekle.",
                    severity = InsightSeverity.ATTENTION
                )
            )
        }

        // 3. Zorlanma / Durdurma örüntüsü
        val recentStops = sorted.takeLast(4).count { it.userRequestedStop || it.fearScore >= 8 }
        if (recentStops >= 2) {
            items.add(
                AiInsightItem(
                    title = if (isEn) "Pacing Adjustment Suggested" else "Tempo Yumuşatma Önerisi",
                    description = if (isEn)
                        "Multiple recent sessions had high distress (8+ SUDS or early stop). Stepping down 1 level builds confidence safely."
                    else
                        "Son oturumlarda yüksek zorlanma (8+ korku veya erken durdurma) görüldü. 1 seviye geride güven tazelemek ilerlemeyi hızlandırır.",
                    severity = InsightSeverity.ATTENTION
                )
            )
        }

        // 4. En iyi ilerleyen fobi
        val bestPhobia = phobiaInsights
            .filter { it.sessionCount >= 2 && (it.fearChange < 0 || it.bpmDeltaChange < 0) }
            .minByOrNull { it.fearChange * 2 + it.bpmDeltaChange / 5 }
        if (bestPhobia != null) {
            items.add(
                AiInsightItem(
                    title = if (isEn) "Top Progress: ${bestPhobia.phobiaName}" else "En İyi Değişim: ${bestPhobia.phobiaName}",
                    description = if (isEn)
                        "SUDS moved from ${bestPhobia.initialFearScore} to ${bestPhobia.latestFearScore}/10 across ${bestPhobia.sessionCount} sessions."
                    else
                        "${bestPhobia.sessionCount} oturumda korku puanı ${bestPhobia.initialFearScore}/10'dan ${bestPhobia.latestFearScore}/10'a düştü.",
                    severity = InsightSeverity.POSITIVE
                )
            )
        }

        // 5. 48 Saatlik değerlendirme korelasyonu
        val highReactionCount = assessmentRecords.count { it.deltaBpm >= 15 }
        if (highReactionCount > 0 && items.size < 4) {
            items.add(
                AiInsightItem(
                    title = if (isEn) "48h Assessment Alignment" else "48 Saatlik Test Uyumu",
                    description = if (isEn)
                        "$highReactionCount phobia(s) showed elevated baseline reactivity in assessment; prioritized gradual exposure is active."
                    else
                        "48 saatlik testte $highReactionCount fobide yüksek nabız tepkisi saptandı; kademeli maruziyet planı buna göre ilerliyor.",
                    severity = InsightSeverity.NEUTRAL
                )
            )
        }

        if (items.isEmpty()) {
            items.add(
                AiInsightItem(
                    title = if (isEn) "Building Your Baseline" else "Temel Profil Oluşturuluyor",
                    description = if (isEn)
                        "Complete a few more exposure sessions so the AI can detect multi-session heart rate and SUDS trends."
                    else
                        "Çoklu oturum nabız ve korku trendlerini çıkarabilmem için birkaç maruziyet oturumu daha tamamla.",
                    severity = InsightSeverity.NEUTRAL
                )
            )
        }

        return items
    }

    private fun buildEmptyReport(isEn: Boolean): ProgressAiReport {
        return ProgressAiReport(
            adaptationScore = 0,
            overallTrend = ChangeTrend.INSUFFICIENT_DATA,
            trendLabel = if (isEn) "Awaiting Data" else "Veri Bekleniyor",
            headline = if (isEn) "No Sessions Analyzed Yet" else "Henüz Oturum Verisi Yok",
            executiveSummary = if (isEn)
                "Complete your first exposure session to unlock offline AI change analysis for heart rate deltas, SUDS fear scores, and recovery speed."
            else
                "İlk maruziyet oturumunu tamamladığında yapay zeka; nabız değişimini, SUDS korku puanı trendini ve toparlanma hızını otomatik olarak analiz edecektir.",
            totalAnalyzedSessions = 0,
            fearScoreChange = 0.0,
            deltaBpmChange = 0.0,
            recoveryEfficiencyPercent = 0,
            phobiaInsights = emptyList(),
            recommendations = listOf(
                AiInsightItem(
                    title = if (isEn) "Ready to Start" else "Analize Hazır",
                    description = if (isEn)
                        "Start an exposure task from the dashboard or let the background stimulus run."
                    else
                        "Ana ekrandan bir maruziyet görevi başlatarak ilk fizyolojik kaydını oluşturabilirsin.",
                    severity = InsightSeverity.NEUTRAL
                )
            )
        )
    }

    private fun formatTrendLabel(trend: ChangeTrend, isEn: Boolean): String = when (trend) {
        ChangeTrend.SIGNIFICANT_IMPROVEMENT -> if (isEn) "Significant Improvement" else "Belirgin İyileşme"
        ChangeTrend.STEADY_PROGRESS -> if (isEn) "Steady Progress" else "Dengeli İlerleme"
        ChangeTrend.STABLE_PLATEAU -> if (isEn) "Stable Plateau" else "Durağan Seyir"
        ChangeTrend.ELEVATED_SENSITIVITY -> if (isEn) "Elevated Sensitivity" else "Artan Hassasiyet"
        ChangeTrend.INSUFFICIENT_DATA -> if (isEn) "Collecting Data" else "Veri Toplanıyor"
    }

    private fun buildHeadline(
        trend: ChangeTrend,
        fearChange: Double,
        bpmChange: Double,
        isEn: Boolean
    ): String = when (trend) {
        ChangeTrend.SIGNIFICANT_IMPROVEMENT ->
            if (isEn) "Clear Desensitization Observed" else "Belirgin Duyarsızlaşma Tespit Edildi"
        ChangeTrend.STEADY_PROGRESS ->
            if (isEn) "Consistent Positive Adaptation" else "Olumlu ve Dengeli Adaptasyon"
        ChangeTrend.STABLE_PLATEAU ->
            if (isEn) "Response Pattern Stabilized" else "Tepki Örüntüsü Dengelendi"
        ChangeTrend.ELEVATED_SENSITIVITY ->
            if (isEn) "Gentler Pacing Recommended" else "Daha Yumuşak Tempo Öneriliyor"
        ChangeTrend.INSUFFICIENT_DATA ->
            if (isEn) "Initial Baseline Recorded" else "İlk Referans Kaydı Alındı"
    }

    private fun buildExecutiveSummary(
        n: Int,
        overallTrend: ChangeTrend,
        fearChange: Double,
        bpmChange: Double,
        recoveryEfficiency: Int,
        recentFearAvg: Double,
        isEn: Boolean
    ): String {
        if (n < 2) {
            return if (isEn)
                "1 session analyzed (recent SUDS ${String.format("%.1f", recentFearAvg)}/10, recovery $recoveryEfficiency%). Complete at least 2 sessions for trend comparison."
            else
                "1 oturum analiz edildi (korku ${String.format("%.1f", recentFearAvg)}/10, toparlanma %$recoveryEfficiency). Değişim karşılaştırması için en az 2 oturum gerekir."
        }
        val fearDir = if (fearChange <= 0) {
            if (isEn) "decreased by ${String.format("%.1f", abs(fearChange))}" else "${String.format("%.1f", abs(fearChange))} puan azaldı"
        } else {
            if (isEn) "increased by ${String.format("%.1f", abs(fearChange))}" else "${String.format("%.1f", abs(fearChange))} puan arttı"
        }
        val bpmDir = if (bpmChange <= 0) {
            if (isEn) "dropped by ${abs(bpmChange).roundToInt()} BPM" else "${abs(bpmChange).roundToInt()} BPM düştü"
        } else {
            if (isEn) "rose by ${abs(bpmChange).roundToInt()} BPM" else "${abs(bpmChange).roundToInt()} BPM arttı"
        }

        return if (isEn) {
            "Across $n sessions, subjective fear $fearDir and heart-rate spikes $bpmDir. Post-stimulus heart rate recovery is $recoveryEfficiency%."
        } else {
            "$n oturumluk süreçte subjektif korku puanı $fearDir, nabız sıçraması $bpmDir. Uyaran sonrası nabız toparlanma verimliliği %$recoveryEfficiency."
        }
    }

    private fun formatSigned(value: Int): String = if (value > 0) "+$value" else "$value"
}
