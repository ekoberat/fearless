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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.data.model.AssessmentRecord
import com.fearless.app.data.model.ExposureSession
import com.fearless.app.data.model.Phobia
import com.fearless.app.engine.ProgressAiEngine
import com.fearless.app.ui.components.AiChangeAnalysisSection
import com.fearless.app.ui.components.FearScoreComparisonChart
import com.fearless.app.ui.components.HeartRateTrendChart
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
fun AnalyticsScreen(
    phobias: List<Phobia>,
    sessions: List<ExposureSession>,
    assessmentRecords: List<AssessmentRecord> = emptyList(),
    language: String = "tr",
    onExportCsv: () -> Unit = {},
    onExportJson: () -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val isEn = language == "en"
    val totalSessions = sessions.size
    val avgFearScore = if (sessions.isNotEmpty()) sessions.map { it.fearScore }.average() else 0.0
    val avgDeltaBpm = if (sessions.isNotEmpty()) sessions.map { it.peakBpm - it.baselineBpm }.average() else 0.0
    val aiReport = remember(sessions, phobias, assessmentRecords, isEn) {
        ProgressAiEngine.analyze(
            sessions = sessions,
            phobias = phobias,
            assessmentRecords = assessmentRecords,
            isEn = isEn
        )
    }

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
                onClick = onNavigateBack,
                modifier = Modifier
                    .size(40.dp)
                    .background(NavyCard, CircleShape)
                    .border(1.dp, NavyBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (isEn) "Back" else "Geri",
                    tint = TextWhite,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = if (isEn) "Progress & Analytics" else "İlerleme ve Grafikler",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isEn) "Physiological & Behavioral Tracking" else "Fizyolojik ve Davranışsal Takip",
                    color = CyanPrimary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Export Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onExportCsv,
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(40.dp)
            ) {
                Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("CSV", color = TextDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onExportJson,
                colors = ButtonDefaults.buttonColors(containerColor = NavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyanPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(40.dp)
            ) {
                Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("JSON", color = CyanPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // High Level Summary Metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnalyticsStatCard(
                title = if (isEn) "Sessions" else "Toplam Oturum",
                value = "$totalSessions",
                modifier = Modifier.weight(1f)
            )
            AnalyticsStatCard(
                title = if (isEn) "Avg. SUDS" else "Ort. Korku",
                value = String.format("%.1f/10", avgFearScore),
                modifier = Modifier.weight(1f)
            )
            AnalyticsStatCard(
                title = if (isEn) "Avg. HR Delta" else "Ort. Nabız",
                value = String.format("+%.0f BPM", avgDeltaBpm),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // AI Değişim ve İlerleme Analizi
        AiChangeAnalysisSection(
            report = aiReport,
            isEn = isEn
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Heart Rate Curve
        HeartRateTrendChart(sessions = sessions)

        Spacer(modifier = Modifier.height(20.dp))

        // Fear Score Bar Chart
        FearScoreComparisonChart(sessions = sessions)

        Spacer(modifier = Modifier.height(20.dp))

        // Phobias Progress Matrix
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(18.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Fobi Bazında Tamamlanan Seviyeler",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                phobias.filter { it.isSelected }.forEach { phobia ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(phobia.type.trName, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Seviye ${phobia.currentLevel}/5 (%${phobia.progressPercent})", color = CyanPrimary, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(NavyBorder, RoundedCornerShape(3.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(phobia.progressPercent / 100f)
                                    .height(6.dp)
                                    .background(CyanPrimary, RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Simulation note
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                Text(
                    text = "Grafikler akıllı saat ve oturum kayıtlarına dayanır. Klinik teşhis amaçlı değildir.",
                    color = TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun AnalyticsStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(NavyCard, RoundedCornerShape(16.dp))
            .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(text = title, color = TextMuted, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = CyanPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
