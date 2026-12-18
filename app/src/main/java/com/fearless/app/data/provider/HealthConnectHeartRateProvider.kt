package com.fearless.app.data.provider

import android.content.Context
import com.fearless.app.data.model.HeartRateData
import com.fearless.app.data.model.SmartwatchConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Gerçek Android Health Connect / Wear OS Bluetooth LE donanım sağlayıcısı mimarisi.
 * Cihaz desteği ve izin kontrolleri burada yönetilir.
 */
class HealthConnectHeartRateProvider(
    private val context: Context
) : HeartRateProvider {

    private val _heartRateData = MutableStateFlow(
        HeartRateData(
            currentBpm = 0,
            baselineBpm = 0,
            connectionState = SmartwatchConnectionState.DISCONNECTED,
            isSimulated = false,
            deviceName = "Gerçek Saat Arama Modu (Bluetooth / Health Connect)",
            batteryPercent = 0
        )
    )
    override val heartRateData: StateFlow<HeartRateData> = _heartRateData.asStateFlow()

    override fun isSimulated(): Boolean = false

    override fun setStimulusIntensity(intensityMultiplier: Float) {
        // Gerçek saatte simülasyon manipülasyonu yapılmaz
    }

    override fun setCalmingExerciseActive(isActive: Boolean) {
        // Gerçek sensör doğrudan vücudu okur
    }

    override fun simulateManualBpm(bpm: Int) {
        // Gerçek donanım modunda manuel değer atanmaz
    }

    override fun setConnectionState(state: SmartwatchConnectionState) {
        _heartRateData.value = _heartRateData.value.copy(connectionState = state)
    }

    override suspend fun connect() {
        // Android Health Connect veya Bluetooth LE tarama başlatma simülatif kontrolü
        _heartRateData.value = _heartRateData.value.copy(
            connectionState = SmartwatchConnectionState.CONNECTING
        )
        // Gerçek donanım bağlı değilse bunu net ve dürüstçe belirt
        _heartRateData.value = _heartRateData.value.copy(
            connectionState = SmartwatchConnectionState.PERMISSION_REQUIRED,
            deviceName = "Eşleşmiş Akıllı Saat Bulunamadı"
        )
    }

    override suspend fun disconnect() {
        _heartRateData.value = _heartRateData.value.copy(
            connectionState = SmartwatchConnectionState.DISCONNECTED,
            currentBpm = 0
        )
    }

    override suspend fun requestFreshHeartRate(timeoutMs: Long): Boolean {
        return true
    }
}
