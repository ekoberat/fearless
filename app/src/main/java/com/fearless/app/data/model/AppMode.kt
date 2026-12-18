package com.fearless.app.data.model

enum class AppMode(val trName: String) {
    NONE("Seçilmedi"),
    WITH_WATCH("Akıllı Saatli Mod (BLE)"),
    WITHOUT_WATCH("Saatsiz Mod (Manuel)")
}
