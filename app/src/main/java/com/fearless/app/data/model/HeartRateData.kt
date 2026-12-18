package com.fearless.app.data.model

enum class SmartwatchConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    PERMISSION_REQUIRED,
    UNSUPPORTED
}

data class HeartRateData(
    val currentBpm: Int = 0,
    val baselineBpm: Int = 70,
    val connectionState: SmartwatchConnectionState = SmartwatchConnectionState.DISCONNECTED,
    val isSimulated: Boolean = false,
    val deviceName: String = "TECNO Watch Pro 2",
    val lastUpdateTimestamp: Long = System.currentTimeMillis(),
    val batteryPercent: Int = 0
)
