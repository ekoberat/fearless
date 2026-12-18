package com.fearless.app.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Outline
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.CountDownTimer
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.fearless.app.FearlessApplication
import com.fearless.app.MainActivity
import com.fearless.app.R
import com.fearless.app.data.model.AppMode
import com.fearless.app.data.model.ExposureSession
import com.fearless.app.data.model.OverlayConfig
import com.fearless.app.data.model.OverlayCornerPosition
import com.fearless.app.data.model.Phobia
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.engine.FearlessAdaptiveDefaults
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.sin

/**
 * FearLess Akıllı Biyo-Geri Bildirim Ekran Üstü Servisi.
 * 
 * - TAM OPAK (Şeffaf değil) fobi fotoğrafı gösterir.
 * - Fotoğraflar kompakt boyutta (64dp) ekranın KÖŞESİNDEN hafifçe peeking (küçük kısmı) şeklinde çıkar.
 * - Ekranda 30 sn ile 1 dk arasında kenar boyunca yavaşça gezinir / sürünür.
 * - Her 5 dakikada bir otomatik tetiklenir.
 * - TECNO Watch Pro 2 nabzını canlı takip eder.
 */
class OverlayStimulusService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var ratingOverlayView: View? = null
    private var currentLayoutParams: WindowManager.LayoutParams? = null
    private var dismissTimer: CountDownTimer? = null
    private var periodicHandler: Handler? = null
    private var periodicRunnable: Runnable? = null

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var biofeedbackJob: Job? = null
    private var crawlAnimationJob: Job? = null

    private lateinit var currentConfig: OverlayConfig
    private var currentActivePhobiaType: PhobiaType = PhobiaType.SPIDER
    private var currentLevelAtExposure: Int = 1
    private var exposureStartTime: Long = 0L
    private var isSchedulerRunning: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildForegroundNotification())

        val repo = (application as FearlessApplication).repository
        currentConfig = repo.overlayConfigFlow.value

        // Servis başladığında 5 saniye sonra ilk uyarını planla (art arda tetiklemeyi önler)
        startAutonomousScheduler(initialDelayMillis = 5_000L)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        when (action) {
            ACTION_STOP_SERVICE -> {
                removeOverlayView()
                periodicHandler?.removeCallbacksAndMessages(null)
                isSchedulerRunning = false
                stopSelf()
            }
            ACTION_TRIGGER_NOW -> {
                // Kullanıcı "Şimdi Test Et" butonuna bastıysa — önce HR iste, sonra göster
                prefetchHeartRateThenShowStimulus()
            }
            ACTION_UPDATE_CONFIG -> {
                val repo = (application as FearlessApplication).repository
                currentConfig = repo.overlayConfigFlow.value
                if (!isSchedulerRunning) {
                    startAutonomousScheduler(initialDelayMillis = FearlessAdaptiveDefaults.getOverlayIntervalMillis())
                }
            }
            else -> {
                if (!isSchedulerRunning) {
                    startAutonomousScheduler(initialDelayMillis = 5_000L)
                }
            }
        }
        return START_STICKY
    }

    private fun startAutonomousScheduler(initialDelayMillis: Long = FearlessAdaptiveDefaults.getOverlayIntervalMillis()) {
        periodicHandler?.removeCallbacksAndMessages(null)
        periodicHandler = Handler(Looper.getMainLooper())
        isSchedulerRunning = true

        val intervalMillis = FearlessAdaptiveDefaults.getOverlayIntervalMillis() // 5 dakika

        periodicRunnable = object : Runnable {
            override fun run() {
                if (isInsideDndHours()) {
                    periodicHandler?.postDelayed(this, intervalMillis)
                    return
                }
                // Her fotoğraftan ÖNCE saatten taze kalp atışı verisi al
                prefetchHeartRateThenShowStimulus()
            }
        }
        periodicHandler?.postDelayed(periodicRunnable!!, initialDelayMillis)
    }

    private fun scheduleNextStimulusIn5Minutes() {
        periodicHandler?.removeCallbacksAndMessages(null)
        if (periodicHandler == null) {
            periodicHandler = Handler(Looper.getMainLooper())
        }
        val repo = (application as FearlessApplication).repository
        val intervalMillis = if (repo.appModeFlow.value == AppMode.WITHOUT_WATCH) {
            // Saatsiz modda rastgele zamanlarda gelsin (3 - 7 dakika arası)
            kotlin.random.Random.nextLong(180_000L, 420_001L)
        } else {
            FearlessAdaptiveDefaults.getOverlayIntervalMillis() // 5 dakika
        }
        periodicRunnable?.let { runnable ->
            periodicHandler?.postDelayed(runnable, intervalMillis)
        }
    }

    private fun isInsideDndHours(): Boolean {
        // 2 Günlük Test modunda DND ASLA aktif olmasın — test 7/24 çalışmalı
        val repo = (application as FearlessApplication).repository
        if (repo.isTwoDayAssessmentActiveFlow.value) return false

        if (!currentConfig.dndEnabled) return false
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val start = currentConfig.dndStartHour
        val end = currentConfig.dndEndHour
        if (start == end) return false // Aynıysa DND yok
        return if (start > end) {
            hour >= start || hour < end
        } else {
            hour in start until end
        }
    }

    /**
     * Her fotoğraftan ÖNCE saatten taze kalp atışı verisi iste, ardından overlay'i göster.
     * Saatsiz modda saate istek atmadan doğrudan gösterir.
     */
    private fun prefetchHeartRateThenShowStimulus() {
        val repo = (application as FearlessApplication).repository
        if (repo.appModeFlow.value == AppMode.WITHOUT_WATCH) {
            mainHandler.post {
                showSequentialStimulusOverlay()
            }
            return
        }

        serviceScope.launch {
            val heartRateProvider = (application as FearlessApplication).heartRateProvider
            android.util.Log.d("FearLessOverlay", "Requesting fresh HR data before stimulus...")
            
            try {
                heartRateProvider.requestFreshHeartRate(timeoutMs = 3000L)
            } catch (e: Exception) {
                android.util.Log.w("FearLessOverlay", "HR prefetch failed, proceeding anyway", e)
            }
            
            // Ana thread'de overlay göster
            mainHandler.post {
                showSequentialStimulusOverlay()
            }
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * Ekranda kesin olarak KÖŞEDE/KENARDA peeking yapan kompakt fobi uyarısını gösterir.
     * 2 Günlük Test modunda sırayla bir fobinin tüm seviyelerini (1 -> 2 -> 3 -> 4) dener,
     * o bitince sonraki fobiye geçer!
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun showSequentialStimulusOverlay() {
        android.util.Log.d("FearLessOverlay", "showSequentialStimulusOverlay() called")

        if (!OverlayPermissionHelper.hasOverlayPermission(this)) {
            android.util.Log.e("FearLessOverlay", "OVERLAY PERMISSION DENIED - cannot show")
            return
        }

        // Eğer şu anda ekranda zaten bir fobi görseli varsa üst üste açma
        if (overlayView != null) {
            return
        }

        val repo = (application as FearlessApplication).repository
        val isAssessmentActive = repo.isTwoDayAssessmentActiveFlow.value

        val (targetPhobiaType, targetLevel) = if (isAssessmentActive) {
            repo.pickNextAssessmentTarget() ?: return
        } else {
            val allPhobias = repo.phobiasFlow.value
            val activePhobias = allPhobias.filter { it.isSelected && !it.isCompleted }
            val p = activePhobias.randomOrNull() ?: allPhobias.filter { !it.isCompleted }.randomOrNull() ?: allPhobias.firstOrNull() ?: return
            Pair(p.type, p.currentLevel.coerceIn(1, 4))
        }

        currentActivePhobiaType = targetPhobiaType
        currentLevelAtExposure = targetLevel
        exposureStartTime = System.currentTimeMillis()

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val density = resources.displayMetrics.density
        val sizePx = (FearlessAdaptiveDefaults.PHOTO_CORNER_SIZE_DP * density).toInt() // 64dp
        val peekingOffsetPx = (FearlessAdaptiveDefaults.PEEKING_HIDE_OFFSET_DP * density).toInt() // 26dp

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )

        // HER ZAMAN KESİN PİKSEL KOORDİNATLARI İÇİN TOP | START KULLAN
        params.gravity = Gravity.TOP or Gravity.START

        val wm = windowManager ?: (getSystemService(Context.WINDOW_SERVICE) as WindowManager)
        val screenWidth: Int
        val screenHeight: Int
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.currentWindowMetrics.bounds
            screenWidth = bounds.width()
            screenHeight = bounds.height()
        } else {
            val dm = resources.displayMetrics
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(dm)
            screenWidth = dm.widthPixels
            screenHeight = dm.heightPixels
        }

        // 1. RASTGELE KÖŞE SEÇİMİ
        val randomCorner = listOf(
            OverlayCornerPosition.TOP_LEFT,
            OverlayCornerPosition.TOP_RIGHT,
            OverlayCornerPosition.BOTTOM_LEFT,
            OverlayCornerPosition.BOTTOM_RIGHT
        ).random()

        var dirY = 1

        when (randomCorner) {
            OverlayCornerPosition.TOP_LEFT -> {
                // Sol üst köşe: X hafif dışarıda (peeking), Y üstte
                params.x = -peekingOffsetPx
                params.y = (45 * density).toInt()
                dirY = 1 // Aşağı doğru yavaşça gezinsin
            }
            OverlayCornerPosition.TOP_RIGHT -> {
                // Sağ üst köşe: X sağ kenardan hafif dışarıda, Y üstte
                params.x = screenWidth - sizePx + peekingOffsetPx
                params.y = (45 * density).toInt()
                dirY = 1 // Aşağı doğru yavaşça gezinsin
            }
            OverlayCornerPosition.BOTTOM_LEFT -> {
                // Sol alt köşe: X solda peeking, Y alt kenarda
                params.x = -peekingOffsetPx
                params.y = screenHeight - sizePx - (95 * density).toInt()
                dirY = -1 // Yukarı doğru gezinsin
            }
            OverlayCornerPosition.BOTTOM_RIGHT -> {
                // Sağ alt köşe: X sağda peeking, Y alt kenarda
                params.x = screenWidth - sizePx + peekingOffsetPx
                params.y = screenHeight - sizePx - (95 * density).toInt()
                dirY = -1 // Yukarı doğru gezinsin
            }
        }

        currentLayoutParams = params

        val view = buildPhotoView(targetPhobiaType, currentLevelAtExposure, sizePx, density)
        overlayView = view

        // Dokunma ve taşıma
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var isClick = false

        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isClick = true
                    crawlAnimationJob?.cancel()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = abs(event.rawX - initialTouchX)
                    val dy = abs(event.rawY - initialTouchY)
                    if (dx > 6 || dy > 6) {
                        isClick = false
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager?.updateViewLayout(v, params)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (isClick) {
                        openAppTask(currentActivePhobiaType)
                        removeOverlayView()
                        scheduleNextStimulusIn5Minutes()
                    }
                    true
                }
                else -> false
            }
        }

        try {
            windowManager?.addView(view, params)

            // YAVAŞ YAVAŞ KENAR BOYUNCA GEZİNME ANİMASYONU
            startSlowCrawlingAnimation(view, params, dirY)

            // 30 SN İLE 1 DAKİKA ARASI KALMA & BIOFEEDBACK
            startBiofeedbackAndTimerLoop(targetPhobiaType, currentLevelAtExposure)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Fobi görselinin kenar boyunca yavaşça gezinmesini sağlayan motor
     */
    private fun startSlowCrawlingAnimation(
        view: View,
        params: WindowManager.LayoutParams,
        dirY: Int
    ) {
        crawlAnimationJob?.cancel()
        crawlAnimationJob = serviceScope.launch {
            var stepTick = 0
            val speed = FearlessAdaptiveDefaults.CRAWL_SPEED_PX

            while (isActive && overlayView != null) {
                delay(FearlessAdaptiveDefaults.CRAWL_STEP_INTERVAL_MS)
                stepTick++

                params.y += (dirY * speed)

                // Hafif canlı salınım (3 derece)
                val wiggleAngle = (sin(stepTick * 0.28) * 3.5).toFloat()
                view.rotation = wiggleAngle

                try {
                    windowManager?.updateViewLayout(view, params)
                } catch (e: Exception) {
                    break
                }
            }
        }
    }

    /**
     * TAM OPAK (Şeffaf olmayan nesne), arka planı silinmiş serbest fobi objesi
     */
    private fun buildPhotoView(type: PhobiaType, level: Int, sizePx: Int, density: Float): View {
        val container = FrameLayout(this).apply {
            layoutParams = WindowManager.LayoutParams(sizePx, sizePx)
            setBackgroundColor(Color.TRANSPARENT)
            alpha = 1.0f
            elevation = 0f // Arka planı silinmiş görselin arkasında kutu gölgesi oluşmasını engeller
        }

        val imageView = ImageView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.FIT_CENTER
            val photoRes = getPhobiaPhotoRes(type, level)
            setImageResource(photoRes)
            clipToOutline = false
        }

        container.addView(imageView)
        return container
    }

    private fun startBiofeedbackAndTimerLoop(type: PhobiaType, level: Int) {
        biofeedbackJob?.cancel()
        dismissTimer?.cancel()

        val heartRateProvider = (application as FearlessApplication).heartRateProvider
        val repo = (application as FearlessApplication).repository

        val appMode = repo.appModeFlow.value
        val durationSeconds = FearlessAdaptiveDefaults.getRandomExposureDurationSeconds()
        val initialBaselineBpm = heartRateProvider.heartRateData.value.currentBpm
        var maxPeakBpm = initialBaselineBpm

        var consecutiveStableSeconds = 0
        var isCurrentlyTriggered = false

        biofeedbackJob = serviceScope.launch {
            var elapsedSeconds = 0

            while (isActive && elapsedSeconds < durationSeconds) {
                delay(1000L)
                elapsedSeconds++

                if (appMode == AppMode.WITH_WATCH) {
                    val hrData = heartRateProvider.heartRateData.value
                    val currentBpm = hrData.currentBpm
                    if (currentBpm > maxPeakBpm) {
                        maxPeakBpm = currentBpm
                    }

                    val baselineBpm = if (initialBaselineBpm > 0) initialBaselineBpm else hrData.baselineBpm
                    val delta = if (currentBpm > 0) (currentBpm - baselineBpm) else 0

                    if (delta > FearlessAdaptiveDefaults.HEART_RATE_STABILIZATION_DELTA_THRESHOLD_BPM) {
                        isCurrentlyTriggered = true
                        consecutiveStableSeconds = 0
                    } else if (currentBpm > 0) {
                        consecutiveStableSeconds++
                    }

                    // Test bittikten sonraki saatli terapi modunda: tetiklenme geçene kadar aynı seviye kalır,
                    // nabız normale dönünce bir sonraki seviyeye geçer.
                    if (!repo.isTwoDayAssessmentActiveFlow.value &&
                        currentBpm > 0 &&
                        consecutiveStableSeconds >= FearlessAdaptiveDefaults.STABILIZATION_REQUIRED_SECONDS
                    ) {
                        isCurrentlyTriggered = false
                        val nextLevel = (currentLevelAtExposure + 1).coerceAtMost(4)
                        if (nextLevel > currentLevelAtExposure) {
                            currentLevelAtExposure = nextLevel
                            repo.updatePhobiaLevel(type, nextLevel)
                            updateOverlayPhoto(type, nextLevel)
                            consecutiveStableSeconds = 0
                            delay(2000L)
                        }
                    }
                }
            }

            removeOverlayView()

            if (repo.isTwoDayAssessmentActiveFlow.value) {
                repo.recordAssessmentStimulus(type, level, initialBaselineBpm, maxPeakBpm)
                scheduleNextStimulusIn5Minutes()
            } else if (appMode == AppMode.WITHOUT_WATCH) {
                // Saatsiz modda fotoğraf gidince ekrana oy verme kısmı çıkar
                showFearRatingOverlay(type, currentLevelAtExposure, elapsedSeconds)
            } else {
                recordBiofeedbackSession(type, currentLevelAtExposure, elapsedSeconds, initialBaselineBpm, maxPeakBpm)
                scheduleNextStimulusIn5Minutes()
            }
        }
    }

    /**
     * Saatsiz modda fotoğraf ekrandan gidince çıkan kompakt 0-10 korku oylama penceresi.
     * 0-4: Normal (seviye artar)
     * 4-7: Korkmuş (pekiştirme)
     * 7-10: Yüksek Fobi (yüksek fobi olarak işaretlenir, aynı seviyede kalır)
     */
    private fun showFearRatingOverlay(type: PhobiaType, level: Int, durationSeconds: Int) {
        if (!OverlayPermissionHelper.hasOverlayPermission(this)) {
            scheduleNextStimulusIn5Minutes()
            return
        }
        removeRatingOverlayView()

        val density = resources.displayMetrics.density
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            (310 * density).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val cardBg = GradientDrawable().apply {
            setColor(Color.parseColor("#1D2432"))
            cornerRadius = 18 * density
            setStroke((1.5f * density).toInt(), Color.parseColor("#4A9EE8"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBg
            setPadding((18 * density).toInt(), (16 * density).toInt(), (18 * density).toInt(), (16 * density).toInt())
        }

        val repo = (application as FearlessApplication).repository
        val isEn = repo.languageFlow.value == "en"

        val titleView = TextView(this).apply {
            text = if (isEn) "${type.enName} (Level $level)" else "${type.trName} (Seviye $level)"
            setTextColor(Color.parseColor("#F1F5F9"))
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        root.addView(titleView)

        val subtitleView = TextView(this).apply {
            text = if (isEn) "How scared did you feel? (0 - 10)" else "Ne kadar korktun? (0 - 10)"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, (4 * density).toInt(), 0, (12 * density).toInt())
        }
        root.addView(subtitleView)

        fun handleVote(score: Int) {
            val category = when {
                score <= 4 -> if (isEn) "Normal (0-4)" else "Normal (0-4)"
                score <= 7 -> if (isEn) "Scared (4-7)" else "Korkmuş (4-7)"
                else -> if (isEn) "High Phobia (7-10)" else "Yüksek Fobi (7-10)"
            }

            // 0-4 arası Normal -> sonraki seviyeye geç; 4-7 ve 7-10 -> aynı seviyede kal / işaretle
            if (score <= 4) {
                val nextLevel = (level + 1).coerceAtMost(4)
                repo.updatePhobiaLevel(type, nextLevel)
            }

            repo.recordSession(
                ExposureSession(
                    phobiaType = type,
                    levelNumber = level,
                    durationSeconds = durationSeconds,
                    baselineBpm = 0,
                    peakBpm = 0,
                    finalBpm = 0,
                    fearScore = score,
                    isOverlayTriggered = true,
                    notes = if (isEn) "Watchless Vote: $score/10 ($category)" else "Saatsiz Mod Oyu: $score/10 ($category)"
                )
            )

            removeRatingOverlayView()
            scheduleNextStimulusIn5Minutes()
        }

        // 2 satırda 0..10 butonları (Satır 1: 0..5, Satır 2: 6..10)
        val rows = listOf(0..5, 6..10)
        for (range in rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(0, (4 * density).toInt(), 0, (4 * density).toInt())
            }

            for (score in range) {
                val btnColor = when {
                    score <= 4 -> "#34C18B" // Normal
                    score <= 7 -> "#F0A23B" // Korkmuş
                    else -> "#E05D5D"       // Yüksek Fobi
                }
                val btnBg = GradientDrawable().apply {
                    setColor(Color.parseColor("#242C3D"))
                    cornerRadius = 10 * density
                    setStroke((1 * density).toInt(), Color.parseColor(btnColor))
                }
                val btn = TextView(this).apply {
                    text = score.toString()
                    setTextColor(Color.parseColor("#F1F5F9"))
                    textSize = 14f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    gravity = Gravity.CENTER
                    background = btnBg
                    val lp = LinearLayout.LayoutParams((40 * density).toInt(), (38 * density).toInt()).apply {
                        setMargins((3 * density).toInt(), 0, (3 * density).toInt(), 0)
                    }
                    layoutParams = lp
                    setOnClickListener { handleVote(score) }
                }
                rowLayout.addView(btn)
            }
            root.addView(rowLayout)
        }

        val legendView = TextView(this).apply {
            text = if (isEn) "0-4 Normal • 4-7 Scared • 7-10 High Phobia" else "0-4 Normal • 4-7 Korkmuş • 7-10 Yüksek Fobi"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 10f
            gravity = Gravity.CENTER
            setPadding(0, (8 * density).toInt(), 0, 0)
        }
        root.addView(legendView)

        ratingOverlayView = root
        try {
            windowManager?.addView(root, params)
        } catch (e: Exception) {
            e.printStackTrace()
            ratingOverlayView = null
            scheduleNextStimulusIn5Minutes()
        }
    }

    private fun removeRatingOverlayView() {
        ratingOverlayView?.let {
            try {
                windowManager?.removeView(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            ratingOverlayView = null
        }
    }

    private fun updateOverlayPhoto(type: PhobiaType, level: Int) {
        val root = overlayView as? FrameLayout ?: return
        val imageView = root.getChildAt(0) as? ImageView ?: return
        val photoRes = getPhobiaPhotoRes(type, level)
        imageView.setImageResource(photoRes)

        val pulse = ScaleAnimation(
            1.0f, 1.12f, 1.0f, 1.12f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 400
            repeatMode = Animation.REVERSE
            repeatCount = 1
        }
        imageView.startAnimation(pulse)
    }

    private fun recordBiofeedbackSession(
        type: PhobiaType,
        level: Int,
        durationSeconds: Int,
        baselineBpm: Int,
        peakBpm: Int
    ) {
        val repo = (application as FearlessApplication).repository
        val session = ExposureSession(
            phobiaType = type,
            levelNumber = level,
            durationSeconds = durationSeconds,
            baselineBpm = baselineBpm,
            peakBpm = peakBpm,
            finalBpm = baselineBpm,
            fearScore = ((peakBpm - baselineBpm) / 3).coerceIn(1, 10),
            isOverlayTriggered = true,
            notes = "Ekran köşesi fobi uyarısı tamamlandı."
        )
        repo.recordSession(session)
    }

    private fun openAppTask(type: PhobiaType) {
        val intent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_OPEN_TASK
            putExtra("EXTRA_PHOBIA_TYPE", type.name)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
    }

    private fun removeOverlayView() {
        dismissTimer?.cancel()
        dismissTimer = null
        biofeedbackJob?.cancel()
        biofeedbackJob = null
        crawlAnimationJob?.cancel()
        crawlAnimationJob = null

        overlayView?.let {
            try {
                windowManager?.removeView(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            overlayView = null
            currentLayoutParams = null
        }
    }

    private fun getPhobiaPhotoRes(type: PhobiaType, level: Int): Int {
        val safeLevel = level.coerceIn(1, 4)
        return when (type) {
            PhobiaType.SPIDER -> when (safeLevel) {
                1 -> R.drawable.phobia_spider_lvl1
                2 -> R.drawable.phobia_spider_lvl2
                3 -> R.drawable.phobia_spider_lvl3
                else -> R.drawable.phobia_spider_lvl4
            }
            PhobiaType.SNAKE -> when (safeLevel) {
                1 -> R.drawable.phobia_snake_lvl1
                2 -> R.drawable.phobia_snake_lvl2
                3 -> R.drawable.phobia_snake_lvl3
                else -> R.drawable.phobia_snake_lvl4
            }
            PhobiaType.DOG -> when (safeLevel) {
                1 -> R.drawable.phobia_dog_lvl1
                2 -> R.drawable.phobia_dog_lvl2
                3 -> R.drawable.phobia_dog_lvl3
                else -> R.drawable.phobia_dog_lvl4
            }
            PhobiaType.NEEDLE -> when (safeLevel) {
                1 -> R.drawable.phobia_needle_lvl1
                2 -> R.drawable.phobia_needle_lvl2
                3 -> R.drawable.phobia_needle_lvl3
                else -> R.drawable.phobia_needle_lvl4
            }
            PhobiaType.BLOOD -> when (safeLevel) {
                1 -> R.drawable.phobia_blood_lvl1
                2 -> R.drawable.phobia_blood_lvl2
                3 -> R.drawable.phobia_blood_lvl3
                else -> R.drawable.phobia_blood_lvl4
            }
            PhobiaType.HEIGHTS -> when (safeLevel) {
                1 -> R.drawable.phobia_heights_lvl1
                2 -> R.drawable.phobia_heights_lvl2
                3 -> R.drawable.phobia_heights_lvl3
                else -> R.drawable.phobia_heights_lvl4
            }
            PhobiaType.DARKNESS -> when (safeLevel) {
                1 -> R.drawable.phobia_darkness_lvl1
                2 -> R.drawable.phobia_darkness_lvl2
                3 -> R.drawable.phobia_darkness_lvl3
                else -> R.drawable.phobia_darkness_lvl4
            }
            PhobiaType.FLIGHT -> when (safeLevel) {
                1 -> R.drawable.phobia_flight_lvl1
                2 -> R.drawable.phobia_flight_lvl2
                3 -> R.drawable.phobia_flight_lvl3
                else -> R.drawable.phobia_flight_lvl4
            }
            PhobiaType.CLAUSTROPHOBIA -> when (safeLevel) {
                1 -> R.drawable.phobia_claustrophobia_lvl1
                2 -> R.drawable.phobia_claustrophobia_lvl2
                3 -> R.drawable.phobia_claustrophobia_lvl3
                else -> R.drawable.phobia_claustrophobia_lvl4
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "FearLess Biyo-Geri Bildirim Servisi",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Fobi maruziyeti arka plan servisi"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val stopIntent = Intent(this, OverlayStimulusService::class.java).apply {
            action = ACTION_STOP_SERVICE
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openIntent = Intent(this, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("FearLess Aktif")
            .setContentText("Fobi maruziyeti köşeden takip ediliyor")
            .setSmallIcon(R.drawable.ic_fearless_logo)
            .setContentIntent(openPendingIntent)
            .addAction(R.drawable.ic_fearless_logo, "Durdur", stopPendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        periodicHandler?.removeCallbacksAndMessages(null)
        removeOverlayView()
        removeRatingOverlayView()
    }

    companion object {
        const val CHANNEL_ID = "fearless_stimulus_channel"
        const val NOTIFICATION_ID = 2001

        const val ACTION_OPEN_TASK = "com.fearless.app.ACTION_OPEN_TASK"
        const val ACTION_STOP_SERVICE = "com.fearless.app.ACTION_STOP_SERVICE"
        const val ACTION_TRIGGER_NOW = "com.fearless.app.ACTION_TRIGGER_NOW"
        const val ACTION_UPDATE_CONFIG = "com.fearless.app.ACTION_UPDATE_CONFIG"
    }
}
