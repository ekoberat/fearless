package com.fearless.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.data.model.ExposureSession
import com.fearless.app.data.model.Phobia
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.engine.ExposureEngine
import com.fearless.app.ui.theme.AlertRed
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

@Composable
fun SessionResultScreen(
    phobiaType: PhobiaType,
    fearScore: Int,
    peakBpm: Int,
    baselineBpm: Int,
    phobias: List<Phobia>,
    pastSessions: List<ExposureSession>,
    onAdvanceLevel: (PhobiaType, Int) -> Unit,
    onNavigateHome: () -> Unit
) {
    val phobia = phobias.find { it.type == phobiaType } ?: phobias.first()
    val deltaBpm = peakBpm - baselineBpm

    val currentSession = ExposureSession(
        phobiaType = phobiaType,
        levelNumber = phobia.currentLevel,
        durationSeconds = 30,
        baselineBpm = baselineBpm,
        peakBpm = peakBpm,
        finalBpm = baselineBpm + 4,
        fearScore = fearScore
    )

    val advice = ExposureEngine.evaluateSession(phobia, currentSession, pastSessions)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onNavigateHome,
                modifier = Modifier
                    .size(40.dp)
                    .background(NavyCard, CircleShape)
                    .border(1.dp, NavyBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Ana Sayfa",
                    tint = TextWhite,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = "Oturum Özeti & Analiz",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${phobia.type.trName} • Seviye ${phobia.currentLevel}",
                    color = CyanPrimary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Big Success Badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(20.dp))
                .border(1.5.dp, if (fearScore <= 4) EmeraldGreen else CyanPrimary, RoundedCornerShape(20.dp))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (fearScore <= 4) EmeraldGreen else CyanPrimary,
                    modifier = Modifier.size(40.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = advice.heading,
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = advice.supportiveMessage,
                    color = TextWhite.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Physiological Metric Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = "Korku Puanı",
                value = "$fearScore / 10",
                subtitle = when {
                    fearScore <= 4 -> "Normal (0-4)"
                    fearScore <= 7 -> "Korkmuş (4-7)"
                    else -> "Yüksek Fobi (7-10)"
                },
                accentColor = when {
                    fearScore <= 4 -> EmeraldGreen
                    fearScore <= 7 -> WarningAmber
                    else -> AlertRed
                },
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                title = "Pik Nabız Değişimi",
                value = "+${deltaBpm} BPM",
                subtitle = "Baz: $baselineBpm • Pik: $peakBpm",
                accentColor = if (deltaBpm > 15) WarningAmber else EmeraldGreen,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Engine Physiological Reasoning
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(16.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
                Text(
                    text = advice.physiologicalSummary,
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Progression Decisions
        if (advice.canAdvanceLevel) {
            Button(
                onClick = {
                    onAdvanceLevel(phobia.type, advice.suggestedLevel)
                    onNavigateHome()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Seviye ${advice.suggestedLevel}'e Geçmeyi Onayla", color = TextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (phobia.currentLevel > 1) {
            Button(
                onClick = {
                    onAdvanceLevel(phobia.type, phobia.currentLevel - 1)
                    onNavigateHome()
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Daha Kolay Seviyeye Geri Dön (Seviye ${phobia.currentLevel - 1})", color = TextMuted, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = onNavigateHome,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (advice.canAdvanceLevel) NavySurface else CyanPrimary
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Ana Sayfaya Dön",
                color = if (advice.canAdvanceLevel) TextWhite else TextDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(NavyCard, RoundedCornerShape(16.dp))
            .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column {
            Text(text = title, color = TextMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = accentColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, color = TextWhite.copy(alpha = 0.7f), fontSize = 10.sp)
        }
    }
}
