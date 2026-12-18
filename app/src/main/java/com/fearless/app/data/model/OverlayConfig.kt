package com.fearless.app.data.model

enum class OverlayCornerPosition(val trLabel: String) {
    TOP_LEFT("Sol Üst"),
    TOP_RIGHT("Sağ Üst"),
    BOTTOM_LEFT("Sol Alt"),
    BOTTOM_RIGHT("Sağ Alt")
}

enum class OverlayAnimationType(val trLabel: String) {
    STATIC("Sabit Görsel"),
    BREATHING("Nefes Alma / Salınım"),
    GENTLE_FLOAT("Hafif Yüzen Hareket")
}

data class OverlayConfig(
    val isEnabled: Boolean = false,
    val selectedPhobiaType: PhobiaType = PhobiaType.SPIDER,
    val corner: OverlayCornerPosition = OverlayCornerPosition.TOP_RIGHT,
    val sizeDp: Int = 68, // 48 - 88 dp
    val durationSeconds: Int = 12, // 5, 10, 15, 30
    val animationType: OverlayAnimationType = OverlayAnimationType.BREATHING,
    val intensityLevel: Int = 1, // 1: Stilize, 2: Detaylı, 3: Yarı-gerçekçi
    val frequencyMinutes: Int = 30, // Gösterim sıklığı (dk)
    val dndEnabled: Boolean = true,
    val dndStartHour: Int = 23, // 23:00 - 08:00
    val dndEndHour: Int = 8
)
