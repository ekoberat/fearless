# FearLess — Akıllı Saat Destekli Biyo-Geri Bildirim ve Kademeli Maruz Bırakma Sistemi

> **Geliştiriciler:** Ahmet Faruk KOÇ, Ekmel Berat ŞOGEN  
> **Okul:** Teknopark İstanbul Mesleki ve Teknik Anadolu Lisesi, Türkiye  
> **Platform:** Android (Kotlin, Jetpack Compose, Material 3, Android 14 / API 34)  
> **Hedef Donanım:** **TECNO Watch Pro 2** (Bluetooth LE GATT Heart Rate Profile `0x180D` / `0x2A37`)  
> **Proje Konumu:** `C:\Users\ahmet faruk\Desktop\FearLess`

---

## 1. Güncel Sistem Mimarisi ve Özellikler

1. **Çift Çalışma Modu (Saatli / Saatsiz):**
   - **Saatli Mod (`WITH_WATCH`):** 48 saatlik otonom değerlendirme testi toplam süreyi aktif fobi sayısına eşit böler (`48 saat / 9 fobi = fobi başına 5 saat 20 dakika`). Fobiler karışık sırada gelir ancak her fobi kendi içinde Seviye 1'den Seviye 4'e artar. Test sonunda tetiklenme tespit edilen fobiler tedaviye alınır; terapi sırasında nabız normale dönene (`±6 BPM`, 5 sn) kadar aynı seviye korunur.
   - **Saatsiz Mod (`WITHOUT_WATCH`):** 48 saatlik test aşaması olmadan rastgele zamanlarda (3–7 dakika arası) fobi görseli köşeden çıkar. Görsel kaybolduktan hemen sonra ekranda **0–10 SUDS Korku Oylama Penceresi** açılır (`0–4 Normal`, `4–7 Korkmuş`, `7–10 Yüksek Fobi`).
2. **Arka Planı Silinmiş, Tam Opak Köşe Görselleri:**
   - 9 fobi × 4 seviye = 36 adet gerçek stok fotoğrafın arka planı temizlenmiştir (`92 dp`, `PHOTO_TRANSPARENCY_ALPHA = 1.0f`, köşe/kenar boyunca yavaş süzülme, 60–120 sn kalma süresi).
3. **Canlı BLE Nabız Ön-Okuma (Pre-fetch):**
   - Saatli modda her uyaran ekrana çıkmadan önce `TecnoWatchBleProvider.requestFreshHeartRate()` ile saatten taze kalp ritmi istenir. Simülasyon döngüleri tamamen kaldırılmıştır.
4. **Çift Dil Desteği (TR / EN) ve Veri Dışa Aktarımı:**
   - Ayarlar ekranından Türkçe / English dil değişimi yapılabilir.
   - Oturum (`ExposureSession`) ve değerlendirme (`AssessmentRecord`) verileri **CSV** ve **JSON** formatında dışa aktarılabilir (`DataExportHelper`).

---

## 2. Temel Yapılandırma (`FearlessAdaptiveDefaults.kt`)

```kotlin
const val OVERLAY_INTERVAL_MINUTES: Int = 5
const val STIMULUS_MIN_DURATION_SECONDS: Int = 60
const val STIMULUS_MAX_DURATION_SECONDS: Int = 120
const val TWO_DAY_ASSESSMENT_HOURS: Int = 48
const val PHOTO_CORNER_SIZE_DP: Int = 92
const val PHOTO_TRANSPARENCY_ALPHA: Float = 1.0f
const val HEART_RATE_STABILIZATION_DELTA_THRESHOLD_BPM: Int = 6
const val STABILIZATION_REQUIRED_SECONDS: Int = 5
```

---

## 3. Testler ve Proje Raporu

- **Birim Testleri (`app/src/test/java/com/fearless/app/BiofeedbackAlgorithmTest.kt`):**
  - Nabız stabilizasyon eşiği (`±6 BPM`), `48h / N` kota bölümü (`19.200.000 ms`), SUDS (`0–4 / 4–7 / 7–10`) sınıflandırması ve çift dilli fobi adları JUnit4 ile doğrulanır:
  ```powershell
  .\gradlew.bat testDebugUnitTest assembleDebug
  ```
- **İngilizce Proje Raporu:** `FearLess_Project_Report.pdf` (3 sayfa, Arial 11 pt, 1,5 satır aralığı; oluşturucu script: `generate_report.py`).
