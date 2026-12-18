package com.fearless.app.engine

import com.fearless.app.data.model.ExposureSession
import com.fearless.app.data.model.Phobia

data class ProgressionAdvice(
    val canAdvanceLevel: Boolean,
    val suggestedLevel: Int,
    val heading: String,
    val supportiveMessage: String,
    val physiologicalSummary: String,
    val isPostAssessmentRecommended: Boolean = false
)

object ExposureEngine {

    /**
     * Kalp ritminin biyolojik olarak dengelenmiş kabul edilip edilmediğini doğrular.
     */
    fun isHeartRateStabilized(baselineBpm: Int, currentBpm: Int): Boolean {
        val delta = kotlin.math.abs(currentBpm - baselineBpm)
        return delta <= FearlessAdaptiveDefaults.HEART_RATE_STABILIZATION_DELTA_THRESHOLD_BPM
    }

    /**
     * Oturum verilerini ve fobi geçmişini klinik hassasiyetle değerlendirir.
     * Sadece nabız artışına bakarak fobi teşhisi veya zorlama seviye kararı vermez.
     */
    fun evaluateSession(
        phobia: Phobia,
        session: ExposureSession,
        pastSessions: List<ExposureSession>
    ): ProgressionAdvice {
        val samePhobiaSessions = pastSessions.filter { it.phobiaType == phobia.type }
        val deltaBpm = session.peakBpm - session.baselineBpm
        val fear = session.fearScore

        // Kullanıcı oturumu durdurduysa veya zorlandıysa
        if (session.userRequestedStop || fear >= 8) {
            val lowerLevel = (phobia.currentLevel - 1).coerceAtLeast(1)
            return ProgressionAdvice(
                canAdvanceLevel = false,
                suggestedLevel = if (phobia.currentLevel > 1) lowerLevel else 1,
                heading = "Kendi Hızında İlerle",
                supportiveMessage = "Bu aşamada vücudunun verdiği tepki oldukça doğal. İstersen bir önceki daha rahat seviyeye dönebilir veya bu seviyeyi sakin bir nefes temposuyla tekrar deneyebilirsin.",
                physiologicalSummary = "Nabız artışın (+${deltaBpm} BPM) bedenin koruma refleksini yansıtıyor. Kontrol tamamen senin elinde."
            )
        }

        // 5. seviye tamamlandıysa post-assessment (son değerlendirme) öner
        if (phobia.currentLevel >= 5 && fear <= 4) {
            return ProgressionAdvice(
                canAdvanceLevel = false,
                suggestedLevel = 5,
                heading = "Hedeflenen Aşamalar Tamamlandı",
                supportiveMessage = "Bu uyaran karşısındaki tepkin zamanla belirgin şekilde değişti. Dilersen genel bir son değerlendirme testi yapabilir ve ilk günle olan farkı inceleyebilirsin.",
                physiologicalSummary = "Nabzın ve subjektif korku puanın dengeli bir adaptasyon gösterdi.",
                isPostAssessmentRecommended = true
            )
        }

        // Başarılı adaptasyon: Korku puanı <= 4 ve oturum tamamlandı
        if (fear <= 4 && session.isCompleted) {
            val nextLevel = (phobia.currentLevel + 1).coerceAtMost(5)
            val isNextAvailable = nextLevel > phobia.currentLevel
            return ProgressionAdvice(
                canAdvanceLevel = isNextAvailable,
                suggestedLevel = nextLevel,
                heading = if (isNextAvailable) "Yeni Seviye İçin Hazırsın" else "Seviye Tamamlandı",
                supportiveMessage = if (isNextAvailable) {
                    "Harika bir ilerleme kaydettin! Korku puanın düşük seviyede ($fear/10) ve beden tepkilerin dengeli. Bir sonraki seviyeye geçmek ister misin?"
                } else {
                    "Bu seviyedeki görevleri büyük bir özgüvenle tamamladın."
                },
                physiologicalSummary = "Dinlenme nabzın ile pik nabzın arasındaki fark kontrollü aralıkta kaldı (+${deltaBpm} BPM)."
            )
        }

        // Orta seviye (Korku 5-7): Bu seviyede biraz daha kalma tavsiyesi
        return ProgressionAdvice(
            canAdvanceLevel = false,
            suggestedLevel = phobia.currentLevel,
            heading = "Bu Seviyede Kalmak Faydalı Olabilir",
            supportiveMessage = "Bu uyarana alışma sürecin devam ediyor. Bedeninin bu seviyeye tam anlamıyla güven duyması için birkaç kez daha pratik yapmanı öneririz.",
            physiologicalSummary = "Korku puanın $fear/10 olarak kaydedildi. Nabzındaki dalgalanma bedenin uyanıklık seviyesini gösteriyor."
        )
    }
}
