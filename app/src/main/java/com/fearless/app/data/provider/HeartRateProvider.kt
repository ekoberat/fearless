package com.fearless.app.data.provider

import com.fearless.app.data.model.HeartRateData
import com.fearless.app.data.model.SmartwatchConnectionState
import kotlinx.coroutines.flow.StateFlow

interface HeartRateProvider {
    val heartRateData: StateFlow<HeartRateData>
    fun isSimulated(): Boolean
    fun setStimulusIntensity(intensityMultiplier: Float) // 0.0f (calm) to 1.0f (peak exposure)
    fun setCalmingExerciseActive(isActive: Boolean)
    fun simulateManualBpm(bpm: Int)
    fun setConnectionState(state: SmartwatchConnectionState)
    suspend fun connect()
    suspend fun disconnect()

    /**
     * Fotoğraf gösterilmeden ÖNCE saatten taze kalp atışı verisi istemek için çağrılır.
     * GATT notification'ları yeniden etkinleştirir ve/veya GATT read yapar.
     * En fazla [timeoutMs] kadar bekler, yeni veri gelirse true döner.
     */
    suspend fun requestFreshHeartRate(timeoutMs: Long = 3000L): Boolean = true
}
