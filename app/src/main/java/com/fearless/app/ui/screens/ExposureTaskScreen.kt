package com.fearless.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.data.model.HeartRateData
import com.fearless.app.data.model.Phobia
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.ui.components.FearRatingSlider
import com.fearless.app.ui.components.HeartRateBadge
import com.fearless.app.ui.components.PhobiaStimulusHost
import com.fearless.app.ui.theme.AlertRed
import com.fearless.app.ui.theme.CyanGlow
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.EmeraldGreen
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavyCard
import com.fearless.app.ui.theme.NavyDeep
import com.fearless.app.ui.theme.NavySurface
import com.fearless.app.ui.theme.TextDark
import com.fearless.app.ui.theme.TextMuted
import com.fearless.app.ui.theme.TextWhite
import com.fearless.app.ui.theme.WarningAmber
import kotlinx.coroutines.delay

@Composable
fun ExposureTaskScreen(
    phobiaType: PhobiaType,
    phobias: List<Phobia>,
    heartRateData: HeartRateData,
    onCompleteTask: (fearScore: Int, peakBpm: Int, baselineBpm: Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    val phobia = phobias.find { it.type == phobiaType } ?: phobias.first()
    val level = phobia.currentLevelDefinition

    var sessionSeconds by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var isBreathingActive by remember { mutableStateOf(false) }
    var baselineBpm by remember { mutableIntStateOf(heartRateData.currentBpm) }
    var peakBpm by remember { mutableIntStateOf(heartRateData.currentBpm) }
    var currentFearRating by remember { mutableIntStateOf(3) }

    // Session timer
    LaunchedEffect(isPaused) {
        while (!isPaused) {
            delay(1000)
            sessionSeconds++
            if (heartRateData.currentBpm > peakBpm) {
                peakBpm = heartRateData.currentBpm
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .size(40.dp)
                    .background(NavyCard, CircleShape)
                    .border(1.dp, NavyBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Geri",
                    tint = TextWhite,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${phobia.type.trName} • Seviye ${phobia.currentLevel}/5",
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Süre: ${sessionSeconds} sn",
                    color = CyanPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Pause / Resume Button
            IconButton(
                onClick = { isPaused = !isPaused },
                modifier = Modifier
                    .size(40.dp)
                    .background(NavyCard, CircleShape)
                    .border(1.dp, if (isPaused) WarningAmber else NavyBorder, CircleShape)
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = "Duraklat",
                    tint = if (isPaused) WarningAmber else TextWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Level Title & Instruction
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(16.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column {
                Text(
                    text = level.title,
                    color = CyanPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = level.description,
                    color = TextWhite,
                    fontSize = 12.sp
                )
                if (level.interactiveInstruction.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Talimat: ${level.interactiveInstruction}",
                        color = CyanGlow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4-7-8 Breathing Guide Modal when user requests calm
        AnimatedVisibility(visible = isBreathingActive) {
            BreathingGuideWidget(onClose = { isBreathingActive = false })
        }

        // Live Stimulus Canvas
        PhobiaStimulusHost(
            phobiaType = phobia.type,
            level = level
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Live Heart Rate & Calm Button Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeartRateBadge(
                heartRateData = heartRateData,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = { isBreathingActive = !isBreathingActive },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBreathingActive) EmeraldGreen else NavyCard
                ),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyanPrimary),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SelfImprovement,
                    contentDescription = null,
                    tint = if (isBreathingActive) TextDark else CyanPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Nefes Al",
                    color = if (isBreathingActive) TextDark else CyanPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 10 Üzerinden Korku Puanı
        val fearCategory = when {
            currentFearRating <= 4 -> "Normal (0-4)" to EmeraldGreen
            currentFearRating <= 7 -> "Korkmuş (4-7)" to WarningAmber
            else -> "Yüksek Fobi (7-10)" to AlertRed
        }

        FearRatingSlider(
            value = currentFearRating,
            onValueChange = { currentFearRating = it },
            title = "10 üzerinden kaç korktun?"
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Durum: ${fearCategory.first}",
            color = fearCategory.second,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Actions: Complete Session / Drop Level / Emergency Stop
        Button(
            onClick = {
                onCompleteTask(currentFearRating, peakBpm, baselineBpm)
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = TextDark)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Oturumu Tamamla ve Değerlendir", color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // "İstediğin Zaman Durdur" güvenliği
        Button(
            onClick = {
                isPaused = true
                onCompleteTask(currentFearRating, peakBpm, baselineBpm)
            },
            colors = ButtonDefaults.buttonColors(containerColor = NavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.StopCircle, contentDescription = null, tint = AlertRed)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Zorlandım / Ara Ver ve Bitir", color = AlertRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun BreathingGuideWidget(onClose: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyCard, RoundedCornerShape(18.dp))
            .border(1.dp, EmeraldGreen, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("4-7-8 Sakinleştirici Nefes Egzersizi", color = EmeraldGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Kapat",
                    color = TextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { onClose() }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(90.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .scale(breatheScale)
                        .background(EmeraldGreen.copy(alpha = 0.2f), CircleShape)
                        .border(1.dp, EmeraldGreen, CircleShape)
                )
                Text(
                    text = if (breatheScale > 1.05f) "Nefes Ver" else "Nefes Al",
                    color = TextWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Burnundan 4 sn nefes al, 7 sn tut, ağzından 8 sn yavaşça bırak.",
                color = TextWhite.copy(alpha = 0.8f),
                fontSize = 11.sp
            )
        }
    }
}
