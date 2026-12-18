package com.fearless.app.data.model

enum class StimulusVisualKind {
    MINIMAL_DRAWING,   // Basit, stilize çizim
    STATIC_VECTOR,     // Sabit belirgin simge
    GENTLE_ANIMATION,  // Hafif hareketli / titreşen uyaran
    INTERACTIVE_TASK,  // Kullanıcı etkileşimli görev (dokunma, yaklaşma, ışık açma)
    ADVANCED_SCENARIO  // Kişiye özel son entegre görev
}

data class StimulusLevel(
    val levelNumber: Int, // 1 to 5
    val title: String,
    val description: String,
    val visualKind: StimulusVisualKind,
    val recommendedDurationSeconds: Int = 30,
    val interactiveInstruction: String = ""
)
