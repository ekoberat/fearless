package com.fearless.app.data.provider

import com.fearless.app.data.model.HeartRateData
import com.fearless.app.data.model.SmartwatchConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

class SimulatedHeartRateProvider(
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) : HeartRateProvider {

    private val _heartRateData = MutableStateFlow(
        HeartRateData(
            currentBpm = 72,
            baselineBpm = 70,
            connectionState = SmartwatchConnectionState.CONNECTED,
            isSimulated = true,
            deviceName = "FearLess Nabız Simülatörü (Demo)",
            batteryPercent = 88
        )
    )
    override val heartRateData: StateFlow<HeartRateData> = _heartRateData.asStateFlow()

    private var simulationJob: Job? = null
    private var baseTargetBpm = 72.0
    private var stimulusIntensity = 0.0f
    private var calmingActive = false
    private var tickCount = 0

    init {
        startLoop()
    }

    private fun startLoop() {
        simulationJob?.cancel()
        simulationJob = scope.launch {
            while (isActive) {
                delay(1200L) // Normal kalp vuruşu güncelleme aralığı
                tickCount++

                val baseline = _heartRateData.value.baselineBpm

                // Uyaran yoğunluğuna göre hedeflenen nabız yükselmesi
                val stimulusElevation = stimulusIntensity * 28.0 // En fazla +28 BPM artış

                // Sakinleşme / nefes egzersizi düşüşü
                val calmingReduction = if (calmingActive) -14.0 else 0.0

                val target = (baseline + stimulusElevation + calmingReduction).coerceIn(58.0, 135.0)

                // Yumuşak geçiş (Exponential moving average)
                baseTargetBpm += (target - baseTargetBpm) * 0.15

                // Doğal HRV (Heart Rate Variability - Kalp atım değişkenliği) mikro dalgalanması
                val hrvSin = sin(tickCount * 0.4) * 2.2
                val randomMicro = (Random.nextDouble() - 0.5) * 1.5

                val calculatedBpm = (baseTargetBpm + hrvSin + randomMicro).toInt().coerceIn(55, 145)

                _heartRateData.value = _heartRateData.value.copy(
                    currentBpm = calculatedBpm,
                    lastUpdateTimestamp = System.currentTimeMillis()
                )
            }
        }
    }

    override fun isSimulated(): Boolean = true

    override fun setStimulusIntensity(intensityMultiplier: Float) {
        stimulusIntensity = intensityMultiplier.coerceIn(0.0f, 1.0f)
    }

    override fun setCalmingExerciseActive(isActive: Boolean) {
        calmingActive = isActive
    }

    override fun simulateManualBpm(bpm: Int) {
        baseTargetBpm = bpm.toDouble()
        _heartRateData.value = _heartRateData.value.copy(
            currentBpm = bpm,
            lastUpdateTimestamp = System.currentTimeMillis()
        )
    }

    override fun setConnectionState(state: SmartwatchConnectionState) {
        _heartRateData.value = _heartRateData.value.copy(
            connectionState = state
        )
    }

    override suspend fun connect() {
        setConnectionState(SmartwatchConnectionState.CONNECTING)
        delay(800)
        setConnectionState(SmartwatchConnectionState.CONNECTED)
        startLoop()
    }

    override suspend fun disconnect() {
        setConnectionState(SmartwatchConnectionState.DISCONNECTED)
        simulationJob?.cancel()
    }

    override suspend fun requestFreshHeartRate(timeoutMs: Long): Boolean {
        return true
    }
}
