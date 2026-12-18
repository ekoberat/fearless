package com.fearless.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.fearless.app.data.model.AppMode
import com.fearless.app.data.model.AssessmentRecord
import com.fearless.app.data.model.ExposureSession
import com.fearless.app.data.model.OverlayConfig
import com.fearless.app.data.model.Phobia
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.engine.FearlessAdaptiveDefaults
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max

class FearlessRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("fearless_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _phobiasFlow = MutableStateFlow<List<Phobia>>(emptyList())
    val phobiasFlow: StateFlow<List<Phobia>> = _phobiasFlow.asStateFlow()

    private val _sessionsFlow = MutableStateFlow<List<ExposureSession>>(emptyList())
    val sessionsFlow: StateFlow<List<ExposureSession>> = _sessionsFlow.asStateFlow()

    private val _overlayConfigFlow = MutableStateFlow(OverlayConfig())
    val overlayConfigFlow: StateFlow<OverlayConfig> = _overlayConfigFlow.asStateFlow()

    private val _hasGivenConsentFlow = MutableStateFlow(false)
    val hasGivenConsentFlow: StateFlow<Boolean> = _hasGivenConsentFlow.asStateFlow()

    private val _languageFlow = MutableStateFlow("tr")
    val languageFlow: StateFlow<String> = _languageFlow.asStateFlow()

    private val _appModeFlow = MutableStateFlow(AppMode.NONE)
    val appModeFlow: StateFlow<AppMode> = _appModeFlow.asStateFlow()

    // 2 Günlük Kapsamlı Test Durumu
    private val _isTwoDayAssessmentActiveFlow = MutableStateFlow(false)
    val isTwoDayAssessmentActiveFlow: StateFlow<Boolean> = _isTwoDayAssessmentActiveFlow.asStateFlow()

    private val _assessmentStartTimeFlow = MutableStateFlow(0L)
    val assessmentStartTimeFlow: StateFlow<Long> = _assessmentStartTimeFlow.asStateFlow()

    private val _assessmentRecordsFlow = MutableStateFlow<Map<PhobiaType, AssessmentRecord>>(emptyMap())
    val assessmentRecordsFlow: StateFlow<Map<PhobiaType, AssessmentRecord>> = _assessmentRecordsFlow.asStateFlow()

    // Sıralı Fobi Değerlendirme İndeksi (0 - 8) ve Seviyesi (1 - 4)
    private val _currentAssessmentPhobiaIndexFlow = MutableStateFlow(0)
    val currentAssessmentPhobiaIndexFlow: StateFlow<Int> = _currentAssessmentPhobiaIndexFlow.asStateFlow()

    private val _currentAssessmentLevelFlow = MutableStateFlow(1)
    val currentAssessmentLevelFlow: StateFlow<Int> = _currentAssessmentLevelFlow.asStateFlow()

    init {
        loadConsent()
        loadLanguage()
        loadAppMode()
        loadPhobias()
        loadSessions()
        loadOverlayConfig()
        loadAssessmentState()
    }

    private fun loadLanguage() {
        _languageFlow.value = prefs.getString(KEY_LANGUAGE, "tr") ?: "tr"
    }

    fun setLanguage(lang: String) {
        val normalized = if (lang == "en") "en" else "tr"
        prefs.edit().putString(KEY_LANGUAGE, normalized).apply()
        _languageFlow.value = normalized
    }

    private fun loadConsent() {
        _hasGivenConsentFlow.value = prefs.getBoolean(KEY_CONSENT, false)
    }

    fun setConsentGiven(given: Boolean) {
        prefs.edit().putBoolean(KEY_CONSENT, given).apply()
        _hasGivenConsentFlow.value = given
    }

    private fun loadAppMode() {
        val modeStr = prefs.getString(KEY_APP_MODE, AppMode.NONE.name) ?: AppMode.NONE.name
        _appModeFlow.value = try {
            AppMode.valueOf(modeStr)
        } catch (e: Exception) {
            AppMode.NONE
        }
    }

    fun setAppMode(mode: AppMode) {
        prefs.edit().putString(KEY_APP_MODE, mode.name).apply()
        _appModeFlow.value = mode
    }

    private fun loadPhobias() {
        val json = prefs.getString(KEY_PHOBIAS, null)
        val list: List<Phobia> = if (json.isNullOrBlank()) {
            val defaults = PhobiaSeedData.getDefaultPhobias()
            savePhobiasInternal(defaults)
            defaults
        } else {
            try {
                val type = object : TypeToken<List<Phobia>>() {}.type
                gson.fromJson(json, type) ?: PhobiaSeedData.getDefaultPhobias()
            } catch (e: Exception) {
                PhobiaSeedData.getDefaultPhobias()
            }
        }
        _phobiasFlow.value = list
    }

    private fun savePhobiasInternal(list: List<Phobia>) {
        val json = gson.toJson(list)
        prefs.edit().putString(KEY_PHOBIAS, json).apply()
        _phobiasFlow.value = list
    }

    fun updatePhobia(updated: Phobia) {
        val current = _phobiasFlow.value.toMutableList()
        val index = current.indexOfFirst { it.type == updated.type }
        if (index != -1) {
            current[index] = updated
        } else {
            current.add(updated)
        }
        savePhobiasInternal(current)
    }

    fun togglePhobiaSelection(type: PhobiaType) {
        val current = _phobiasFlow.value.map { phobia ->
            if (phobia.type == type) {
                phobia.copy(isSelected = !phobia.isSelected)
            } else phobia
        }
        savePhobiasInternal(current)
    }

    fun selectAllPhobias(select: Boolean) {
        val current = _phobiasFlow.value.map { it.copy(isSelected = select) }
        savePhobiasInternal(current)
    }

    fun updatePhobiaLevel(type: PhobiaType, newLevel: Int) {
        val current = _phobiasFlow.value.map { phobia ->
            if (phobia.type == type) {
                val clampedLevel = newLevel.coerceIn(1, 5)
                val newProgress = (clampedLevel * 20).coerceIn(0, 100)
                val isCompleted = clampedLevel >= 5
                phobia.copy(
                    currentLevel = clampedLevel,
                    progressPercent = newProgress,
                    isCompleted = isCompleted
                )
            } else phobia
        }
        savePhobiasInternal(current)
    }

    private fun loadSessions() {
        val json = prefs.getString(KEY_SESSIONS, null)
        val list: List<ExposureSession> = if (json.isNullOrBlank()) {
            getSampleSessions()
        } else {
            try {
                val type = object : TypeToken<List<ExposureSession>>() {}.type
                gson.fromJson(json, type) ?: getSampleSessions()
            } catch (e: Exception) {
                getSampleSessions()
            }
        }
        _sessionsFlow.value = list
    }

    private fun getSampleSessions(): List<ExposureSession> {
        val now = System.currentTimeMillis()
        val day = 86400000L
        return listOf(
            ExposureSession(
                phobiaType = PhobiaType.SPIDER,
                levelNumber = 1,
                timestamp = now - day * 4,
                durationSeconds = 25,
                baselineBpm = 72,
                peakBpm = 94,
                finalBpm = 78,
                fearScore = 8,
                notes = "İlk temas, stilize çizim"
            ),
            ExposureSession(
                phobiaType = PhobiaType.SPIDER,
                levelNumber = 1,
                timestamp = now - day * 3,
                durationSeconds = 30,
                baselineBpm = 71,
                peakBpm = 86,
                finalBpm = 73,
                fearScore = 6,
                notes = "İkinci deneme, daha sakin nefes"
            )
        )
    }

    fun recordSession(session: ExposureSession) {
        val current = _sessionsFlow.value.toMutableList()
        current.add(0, session)
        val json = gson.toJson(current)
        prefs.edit().putString(KEY_SESSIONS, json).apply()
        _sessionsFlow.value = current

        val phobia = _phobiasFlow.value.find { it.type == session.phobiaType }
        if (phobia != null) {
            val updated = phobia.copy(
                completedTasksCount = phobia.completedTasksCount + 1,
                progressPercent = ((phobia.currentLevel * 20) + 10).coerceAtMost(100)
            )
            updatePhobia(updated)
        }
    }

    private fun loadOverlayConfig() {
        val json = prefs.getString(KEY_OVERLAY, null)
        val config: OverlayConfig = if (json.isNullOrBlank()) {
            OverlayConfig()
        } else {
            try {
                gson.fromJson(json, OverlayConfig::class.java) ?: OverlayConfig()
            } catch (e: Exception) {
                OverlayConfig()
            }
        }
        _overlayConfigFlow.value = config
    }

    fun updateOverlayConfig(config: OverlayConfig) {
        val json = gson.toJson(config)
        prefs.edit().putString(KEY_OVERLAY, json).apply()
        _overlayConfigFlow.value = config
    }

    // --------------------------------------------------------------------------
    // 2 GÜNLÜK KAPSAMLI FOBİ DEĞERLENDİRME TESTİ MOTORU
    // --------------------------------------------------------------------------

    private fun loadAssessmentState() {
        val active = prefs.getBoolean(KEY_ASSESSMENT_ACTIVE, false)
        val start = prefs.getLong(KEY_ASSESSMENT_START, 0L)
        val json = prefs.getString(KEY_ASSESSMENT_RECORDS, null)
        val phobiaIndex = prefs.getInt(KEY_ASSESSMENT_PHOBIA_INDEX, 0)
        val level = prefs.getInt(KEY_ASSESSMENT_LEVEL, 1)

        _isTwoDayAssessmentActiveFlow.value = active
        _assessmentStartTimeFlow.value = start
        _currentAssessmentPhobiaIndexFlow.value = phobiaIndex
        _currentAssessmentLevelFlow.value = level

        val map: Map<PhobiaType, AssessmentRecord> = if (!json.isNullOrBlank()) {
            try {
                val typeToken = object : TypeToken<Map<PhobiaType, AssessmentRecord>>() {}.type
                gson.fromJson(json, typeToken) ?: createDefaultAssessmentMap()
            } catch (e: Exception) {
                createDefaultAssessmentMap()
            }
        } else {
            createDefaultAssessmentMap()
        }
        _assessmentRecordsFlow.value = map
    }

    private fun createDefaultAssessmentMap(): Map<PhobiaType, AssessmentRecord> {
        return PhobiaType.values().associateWith { type ->
            AssessmentRecord(phobiaType = type)
        }
    }

    private var lastShownAssessmentPhobia: PhobiaType? = null

    /**
     * 48 saatlik test süresini fobi sayısına böler.
     * Henüz süresi dolmamış fobiler arasından RASTGELE bir fobi seçer,
     * ancak her fobi kendi içinde en az tetikleyenden (Seviye 1) başlayarak 4'e doğru artar.
     * Tüm fobiler tamamlandıysa null döner.
     */
    fun pickNextAssessmentTarget(): Pair<PhobiaType, Int>? {
        val allTypes = PhobiaType.values()
        val perPhobiaQuotaMillis = FearlessAdaptiveDefaults.getPerPhobiaAssessmentMillis(allTypes.size)
        val records = _assessmentRecordsFlow.value

        val incomplete = allTypes.mapNotNull { type ->
            val rec = records[type] ?: AssessmentRecord(phobiaType = type)
            if (!rec.isCompleted && rec.elapsedMillis < perPhobiaQuotaMillis) rec else null
        }

        if (incomplete.isEmpty()) {
            return null
        }

        val pool = incomplete.filter { it.phobiaType != lastShownAssessmentPhobia }.ifEmpty { incomplete }
        val chosen = pool.random()

        val progress = (chosen.elapsedMillis.toFloat() / perPhobiaQuotaMillis.toFloat()).coerceIn(0f, 1f)
        val levelByTime = when {
            progress < 0.25f -> 1
            progress < 0.50f -> 2
            progress < 0.75f -> 3
            else -> 4
        }
        val targetLevel = if (chosen.exposuresCount == 0) 1 else maxOf(chosen.currentLevel, levelByTime).coerceIn(1, 4)

        val chosenIndex = allTypes.indexOf(chosen.phobiaType).coerceAtLeast(0)
        _currentAssessmentPhobiaIndexFlow.value = chosenIndex
        _currentAssessmentLevelFlow.value = targetLevel
        prefs.edit()
            .putInt(KEY_ASSESSMENT_PHOBIA_INDEX, chosenIndex)
            .putInt(KEY_ASSESSMENT_LEVEL, targetLevel)
            .apply()

        return Pair(chosen.phobiaType, targetLevel)
    }

    fun getCurrentAssessmentTarget(): Pair<PhobiaType, Int> {
        return pickNextAssessmentTarget() ?: Pair(PhobiaType.values().first(), 1)
    }

    fun startTwoDayAssessment() {
        val now = System.currentTimeMillis()
        val allFinished = _assessmentRecordsFlow.value.values.isNotEmpty() &&
                _assessmentRecordsFlow.value.values.all { it.isCompleted }

        if (allFinished) {
            val resetMap = createDefaultAssessmentMap()
            _assessmentRecordsFlow.value = resetMap
            prefs.edit().putString(KEY_ASSESSMENT_RECORDS, gson.toJson(resetMap)).apply()
            lastShownAssessmentPhobia = null
        }

        prefs.edit()
            .putBoolean(KEY_ASSESSMENT_ACTIVE, true)
            .putLong(KEY_ASSESSMENT_START, now)
            .apply()

        _isTwoDayAssessmentActiveFlow.value = true
        _assessmentStartTimeFlow.value = now

        // İlk rastgele hedefi (Seviye 1) hazırla
        pickNextAssessmentTarget()

        // Test süresince tüm fobileri rotasyona dahil et
        selectAllPhobias(true)

        // Overlay servisini aktif et
        val updatedConfig = _overlayConfigFlow.value.copy(isEnabled = true)
        updateOverlayConfig(updatedConfig)
    }

    fun stopTwoDayAssessment() {
        prefs.edit().putBoolean(KEY_ASSESSMENT_ACTIVE, false).apply()
        _isTwoDayAssessmentActiveFlow.value = false
    }

    /**
     * 48 saatlik test bittiğinde kalp ritmi yükselmiş (tetiklenmiş) fobileri aktif eder
     * ve her birini tetiklenmenin başladığı seviyeden terapiye alır.
     */
    fun applyTriggeredPhobiasFromAssessment(records: Map<PhobiaType, AssessmentRecord>) {
        val triggeredTypes = records.values.filter { it.deltaBpm >= 7 }.map { it.phobiaType }.toSet()
        val updated = _phobiasFlow.value.map { phobia ->
            val rec = records[phobia.type]
            val shouldSelect = if (triggeredTypes.isNotEmpty()) phobia.type in triggeredTypes else true
            val startLvl = if (rec != null && rec.deltaBpm >= 7) rec.triggeredLevel.coerceIn(1, 4) else 1
            phobia.copy(
                isSelected = shouldSelect,
                currentLevel = startLvl,
                isCompleted = false,
                progressPercent = (startLvl * 20).coerceIn(0, 100)
            )
        }
        savePhobiasInternal(updated)
    }

    fun recordAssessmentStimulus(
        phobiaType: PhobiaType,
        level: Int,
        baselineBpm: Int,
        peakBpm: Int,
        slotDurationMillis: Long = FearlessAdaptiveDefaults.OVERLAY_INTERVAL_MILLIS
    ) {
        val allTypes = PhobiaType.values()
        val perPhobiaQuotaMillis = FearlessAdaptiveDefaults.getPerPhobiaAssessmentMillis(allTypes.size)

        val delta = max(0, peakBpm - baselineBpm)
        val currentMap = _assessmentRecordsFlow.value.toMutableMap()
        val prev = currentMap[phobiaType] ?: AssessmentRecord(phobiaType = phobiaType)
        val newExposuresCount = prev.exposuresCount + 1
        val maxDelta = max(delta, prev.deltaBpm)
        val maxPeak = max(peakBpm, prev.peakBpm)
        val newCompletedLevels = max(level, prev.completedLevels).coerceIn(0, 4)

        val newElapsed = (prev.elapsedMillis + slotDurationMillis).coerceAtMost(perPhobiaQuotaMillis)
        val progress = (newElapsed.toFloat() / perPhobiaQuotaMillis.toFloat()).coerceIn(0f, 1f)
        val nextLevelByTime = when {
            progress < 0.25f -> 1
            progress < 0.50f -> 2
            progress < 0.75f -> 3
            else -> 4
        }
        val nextLevelForPhobia = maxOf(level, nextLevelByTime).coerceIn(1, 4)
        val isThisPhobiaFinished = newElapsed >= perPhobiaQuotaMillis

        val intensity = when {
            maxDelta >= 14 -> "YÜKSEK TEPKİ (+${maxDelta} BPM)"
            maxDelta >= 7 -> "ORTA TEPKİ (+${maxDelta} BPM)"
            else -> "DÜŞÜK TEPKİ (+${maxDelta} BPM)"
        }

        val newTriggeredLevel = if (delta >= prev.deltaBpm && delta >= 7) level else prev.triggeredLevel

        val updatedRecord = prev.copy(
            baselineBpm = baselineBpm,
            peakBpm = maxPeak,
            deltaBpm = maxDelta,
            reactionIntensity = intensity,
            exposuresCount = newExposuresCount,
            completedLevels = newCompletedLevels,
            currentLevel = nextLevelForPhobia,
            triggeredLevel = newTriggeredLevel,
            elapsedMillis = newElapsed,
            isCompleted = isThisPhobiaFinished,
            lastTimestamp = System.currentTimeMillis()
        )
        currentMap[phobiaType] = updatedRecord

        val json = gson.toJson(currentMap)
        prefs.edit().putString(KEY_ASSESSMENT_RECORDS, json).apply()
        _assessmentRecordsFlow.value = currentMap

        lastShownAssessmentPhobia = phobiaType

        // Tüm fobiler kendi kotasını tamamladıysa 48 saatlik testi bitir ve tetiklenen fobileri tedaviye al
        val allDone = allTypes.all { t ->
            val rec = currentMap[t]
            rec != null && (rec.isCompleted || rec.elapsedMillis >= perPhobiaQuotaMillis)
        }
        if (allDone) {
            applyTriggeredPhobiasFromAssessment(currentMap)
            stopTwoDayAssessment()
        }

        // Oturumlara da kaydet
        recordSession(
            ExposureSession(
                phobiaType = phobiaType,
                levelNumber = level,
                timestamp = System.currentTimeMillis(),
                durationSeconds = FearlessAdaptiveDefaults.getRandomExposureDurationSeconds(),
                baselineBpm = baselineBpm,
                peakBpm = peakBpm,
                finalBpm = baselineBpm + (delta / 2),
                fearScore = (delta / 3).coerceIn(1, 10),
                notes = "${phobiaType.trName} Seviye $level Değerlendirmesi"
            )
        )
    }

    fun clearAllData() {
        prefs.edit().clear().apply()
        val defaults = PhobiaSeedData.getDefaultPhobias()
        _phobiasFlow.value = defaults
        _sessionsFlow.value = emptyList()
        _overlayConfigFlow.value = OverlayConfig()
        _hasGivenConsentFlow.value = false
        _appModeFlow.value = AppMode.NONE
        _isTwoDayAssessmentActiveFlow.value = false
        _assessmentStartTimeFlow.value = 0L
        _currentAssessmentPhobiaIndexFlow.value = 0
        _currentAssessmentLevelFlow.value = 1
        _assessmentRecordsFlow.value = createDefaultAssessmentMap()
    }

    /**
     * Deneysel analiz için oturum (ExposureSession) verilerini CSV formatında dışa aktarır.
     */
    fun exportSessionsAsCsv(): String {
        val sb = StringBuilder()
        sb.appendLine("timestamp_ms,phobia_id,phobia_en,level,duration_sec,baseline_bpm,peak_bpm,final_bpm,delta_bpm,suds_score,overlay_triggered,notes")
        for (s in _sessionsFlow.value) {
            val delta = s.peakBpm - s.baselineBpm
            val cleanNotes = s.notes.replace(",", ";").replace("\n", " ")
            sb.appendLine(
                "${s.timestamp},${s.phobiaType.id},${s.phobiaType.enName},${s.levelNumber}," +
                "${s.durationSeconds},${s.baselineBpm},${s.peakBpm},${s.finalBpm},$delta," +
                "${s.fearScore},${s.isOverlayTriggered},\"$cleanNotes\""
            )
        }
        return sb.toString()
    }

    /**
     * Tüm değerlendirme ve oturum verilerini yapılandırılmış JSON formatında dışa aktarır.
     */
    fun exportResearchDataAsJson(): String {
        val payload = mapOf(
            "exportedAt" to System.currentTimeMillis(),
            "appMode" to _appModeFlow.value.name,
            "language" to _languageFlow.value,
            "assessmentRecords" to _assessmentRecordsFlow.value.values.toList(),
            "sessions" to _sessionsFlow.value,
            "phobiaProgress" to _phobiasFlow.value
        )
        return gson.toJson(payload)
    }

    companion object {
        private const val KEY_PHOBIAS = "key_phobias"
        private const val KEY_SESSIONS = "key_sessions"
        private const val KEY_OVERLAY = "key_overlay"
        private const val KEY_CONSENT = "key_consent"
        private const val KEY_LANGUAGE = "key_language"
        private const val KEY_APP_MODE = "key_app_mode"
        private const val KEY_ASSESSMENT_ACTIVE = "key_assessment_active"
        private const val KEY_ASSESSMENT_START = "key_assessment_start"
        private const val KEY_ASSESSMENT_RECORDS = "key_assessment_records"
        private const val KEY_ASSESSMENT_PHOBIA_INDEX = "key_assessment_phobia_index"
        private const val KEY_ASSESSMENT_LEVEL = "key_assessment_level"
    }
}
