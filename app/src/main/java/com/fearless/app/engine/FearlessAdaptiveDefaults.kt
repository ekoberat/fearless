package com.fearless.app.engine

import kotlin.random.Random

/**
 * ==============================================================================
 *                     FEARLESS OTOMATİK AYARLAR VE SÜRE YAPILANDIRMASI
 * ==============================================================================
 */
object FearlessAdaptiveDefaults {

    // --------------------------------------------------------------------------
    // 1. UYARAN SIKLIĞI VE EKRANDA KALMA SÜRESİ (KULLANICI KURALI)
    // --------------------------------------------------------------------------

    /**
     * Her kaç dakikada bir fobi uyarısının çıkacağı (5 dakika)
     */
    const val OVERLAY_INTERVAL_MINUTES: Int = 5
    const val OVERLAY_INTERVAL_MILLIS: Long = OVERLAY_INTERVAL_MINUTES * 60 * 1000L

    /**
     * Ekranda fotoğrafın kalacağı MİNİMUM süre (60 saniye / 1 dakika)
     */
    const val STIMULUS_MIN_DURATION_SECONDS: Int = 60

    /**
     * Ekranda fotoğrafın kalacağı MAKSİMUM süre (120 saniye / 2 dakika)
     */
    const val STIMULUS_MAX_DURATION_SECONDS: Int = 120

    /**
     * 2 Günlük Kapsamlı Fobi Testi Süresi (48 Saat)
     */
    const val TWO_DAY_ASSESSMENT_HOURS: Int = 48
    const val TWO_DAY_ASSESSMENT_MILLIS: Long = TWO_DAY_ASSESSMENT_HOURS * 3600 * 1000L

    // Geriye dönük uyumluluk takma adları
    const val FALLBACK_STIMULUS_MIN_DURATION_SECONDS: Int = STIMULUS_MIN_DURATION_SECONDS
    const val FALLBACK_STIMULUS_MAX_DURATION_SECONDS: Int = STIMULUS_MAX_DURATION_SECONDS
    const val FALLBACK_INTERVAL_MIN_MINUTES: Int = OVERLAY_INTERVAL_MINUTES
    const val FALLBACK_INTERVAL_MAX_MINUTES: Int = OVERLAY_INTERVAL_MINUTES


    // --------------------------------------------------------------------------
    // 2. KÖŞEDEN GİZLİCE ÇIKMA & YAVAŞ GEZİNME (PEEKING & CRAWL)
    // --------------------------------------------------------------------------

    /**
     * Görselin köşe/kenar boyutu (Kullanıcı isteğiyle 92dp)
     */
    const val PHOTO_CORNER_SIZE_DP: Int = 92

    /**
     * Görselin yuvarlatılmış köşe yarıçapı (dp)
     */
    const val PHOTO_CORNER_RADIUS_DP: Int = 18

    /**
     * Görselin sadece bir kısmının görünmesi için başlangıç gizlenme payı (dp)
     */
    const val PEEKING_HIDE_OFFSET_DP: Int = 28

    /**
     * Yavaşça gezinme animasyonunun adım aralığı (milisaniye)
     */
    const val CRAWL_STEP_INTERVAL_MS: Long = 130L

    /**
     * Her adımda kaç piksel ilerleyeceği (Çok yavaş süzülme)
     */
    const val CRAWL_SPEED_PX: Int = 2

    /**
     * Şeffaflık seviyesi (Kullanıcı isteğiyle TAM OPAK yapıldı: 1.0f)
     */
    const val PHOTO_TRANSPARENCY_ALPHA: Float = 1.0f


    // --------------------------------------------------------------------------
    // 3. TECNO WATCH PRO 2 İLE KALP RİTMİ DENGELEME EŞİKLERİ
    // --------------------------------------------------------------------------

    const val HEART_RATE_STABILIZATION_DELTA_THRESHOLD_BPM: Int = 6
    const val STABILIZATION_REQUIRED_SECONDS: Int = 5

    // Varsayılan DND saatleri (kullanıcı OverlayConfig'den değiştirebilir)
    const val DND_START_HOUR: Int = 23
    const val DND_END_HOUR: Int = 8


    // --------------------------------------------------------------------------
    // YARDIMCI HESAPLAMA FONKSİYONLARI
    // --------------------------------------------------------------------------

    fun getRandomExposureDurationSeconds(): Int {
        return Random.nextInt(STIMULUS_MIN_DURATION_SECONDS, STIMULUS_MAX_DURATION_SECONDS + 1)
    }

    fun getRandomFallbackDurationSeconds(): Int = getRandomExposureDurationSeconds()

    fun getOverlayIntervalMillis(): Long {
        return OVERLAY_INTERVAL_MILLIS
    }

    fun getRandomFallbackIntervalMillis(): Long = getOverlayIntervalMillis()

    /**
     * 48 saatlik toplam test süresini aktif fobi sayısına böler.
     * Örn: 9 fobi -> fobi başına 5 saat 20 dakika.
     */
    fun getPerPhobiaAssessmentMillis(phobiaCount: Int): Long {
        val safeCount = phobiaCount.coerceAtLeast(1)
        return TWO_DAY_ASSESSMENT_MILLIS / safeCount
    }
}
