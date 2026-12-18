package com.fearless.app.data.model

data class Phobia(
    val type: PhobiaType,
    val isSelected: Boolean = false,
    val currentLevel: Int = 1, // 1 to 5
    val isCompleted: Boolean = false,
    val progressPercent: Int = 0, // 0 - 100
    val completedTasksCount: Int = 0,
    val initialAssessmentFearScore: Int? = null,
    val finalAssessmentFearScore: Int? = null,
    val initialBaselineBpm: Int? = null,
    val levels: List<StimulusLevel> = emptyList()
) {
    val currentLevelDefinition: StimulusLevel
        get() = levels.find { it.levelNumber == currentLevel } ?: levels.firstOrNull() ?: StimulusLevel(
            levelNumber = 1,
            title = "Başlangıç Seviyesi",
            description = "Düşük yoğunluklu stilize içerik",
            visualKind = StimulusVisualKind.MINIMAL_DRAWING
        )
}
