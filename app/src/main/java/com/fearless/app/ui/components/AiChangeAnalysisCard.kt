package com.fearless.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.engine.AiInsightItem
import com.fearless.app.engine.ChangeTrend
import com.fearless.app.engine.InsightSeverity
import com.fearless.app.engine.PhobiaChangeInsight
import com.fearless.app.engine.ProgressAiReport
import com.fearless.app.ui.theme.AlertRed
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.EmeraldGreen
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavyCard
import com.fearless.app.ui.theme.NavyCardElevated
import com.fearless.app.ui.theme.NavySurface
import com.fearless.app.ui.theme.TealAccent
import com.fearless.app.ui.theme.TextMuted
import com.fearless.app.ui.theme.TextWhite
import com.fearless.app.ui.theme.WarningAmber
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun AiChangeAnalysisSection(
    report: ProgressAiReport,
    isEn: Boolean,
    modifier: Modifier = Modifier
) {
    val trendColor = trendColor(report.overallTrend)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Ana AI Değişim Analizi Kartı
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCardElevated, RoundedCornerShape(18.dp))
                .border(1.dp, CyanPrimary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Üst rozet ve Trend etiketi
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(CyanPrimary.copy(alpha = 0.18f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = CyanPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isEn) "FearLess AI • Change Analysis" else "FearLess AI • Değişim Analizi",
                                color = CyanPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = report.headline,
                                color = TextWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(trendColor.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                            .border(1.dp, trendColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = report.trendLabel,
                            color = trendColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Adaptasyon Skoru Çubuğu
                if (report.totalAnalyzedSessions > 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "Adaptation Score" else "Adaptasyon Skoru",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "${report.adaptationScore}/100",
                                color = trendColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(NavySurface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((report.adaptationScore / 100f).coerceIn(0.05f, 1f))
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(trendColor)
                            )
                        }
                    }

                    // 3'lü Değişim Özeti (SUDS Değişimi, Nabız Sıçrama Değişimi, Toparlanma)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChangeDeltaChip(
                            label = if (isEn) "SUDS Δ" else "Korku Δ",
                            value = formatDoubleDelta(report.fearScoreChange, ""),
                            isPositiveGood = true,
                            rawDelta = report.fearScoreChange,
                            modifier = Modifier.weight(1f)
                        )
                        ChangeDeltaChip(
                            label = if (isEn) "HR Spike Δ" else "Nabız Δ",
                            value = formatDoubleDelta(report.deltaBpmChange, " BPM", integer = true),
                            isPositiveGood = true,
                            rawDelta = report.deltaBpmChange,
                            modifier = Modifier.weight(1f)
                        )
                        ChangeDeltaChip(
                            label = if (isEn) "Recovery" else "Toparlanma",
                            value = "%${report.recoveryEfficiencyPercent}",
                            isPositiveGood = false,
                            rawDelta = -report.recoveryEfficiencyPercent.toDouble(),
                            neutralHighlight = report.recoveryEfficiencyPercent >= 60,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // AI Özet Metni
                Text(
                    text = report.executiveSummary,
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        // AI Bulgular ve Kişisel Öneriler
        if (report.recommendations.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(18.dp))
                    .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isEn) "AI Findings & Recommendations" else "AI Bulguları ve Öneriler",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    report.recommendations.forEach { item ->
                        AiRecommendationRow(item = item)
                    }
                }
            }
        }

        // Fobi Bazlı Değişim Kartları
        if (report.phobiaInsights.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(18.dp))
                    .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isEn) "Change by Phobia" else "Fobi Bazlı Değişim İncelemesi",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    report.phobiaInsights.forEach { insight ->
                        PhobiaChangeRow(insight = insight, isEn = isEn)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangeDeltaChip(
    label: String,
    value: String,
    isPositiveGood: Boolean,
    rawDelta: Double,
    neutralHighlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val valueColor = when {
        neutralHighlight -> EmeraldGreen
        isPositiveGood && rawDelta < -0.1 -> EmeraldGreen
        isPositiveGood && rawDelta > 0.5 -> AlertRed
        else -> CyanPrimary
    }

    Box(
        modifier = modifier
            .background(NavySurface, RoundedCornerShape(12.dp))
            .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column {
            Text(text = label, color = TextMuted, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AiRecommendationRow(item: AiInsightItem) {
    val (icon, tint) = when (item.severity) {
        InsightSeverity.POSITIVE -> Icons.Default.CheckCircle to EmeraldGreen
        InsightSeverity.ATTENTION -> Icons.Default.Warning to WarningAmber
        InsightSeverity.NEUTRAL -> Icons.Default.Info to CyanPrimary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavySurface, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = item.title,
                color = TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = item.description,
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun PhobiaChangeRow(
    insight: PhobiaChangeInsight,
    isEn: Boolean
) {
    val color = trendColor(insight.trend)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavySurface, RoundedCornerShape(12.dp))
            .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${insight.phobiaName} (${insight.sessionCount} ${if (isEn) "sessions" else "oturum"})",
                color = TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${insight.initialFearScore} → ${insight.latestFearScore}/10",
                color = color,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = insight.summary,
            color = TextMuted,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )
    }
}

private fun trendColor(trend: ChangeTrend): Color = when (trend) {
    ChangeTrend.SIGNIFICANT_IMPROVEMENT -> EmeraldGreen
    ChangeTrend.STEADY_PROGRESS -> TealAccent
    ChangeTrend.STABLE_PLATEAU -> CyanPrimary
    ChangeTrend.ELEVATED_SENSITIVITY -> WarningAmber
    ChangeTrend.INSUFFICIENT_DATA -> TextMuted
}

private fun formatDoubleDelta(value: Double, suffix: String, integer: Boolean = false): String {
    if (abs(value) < 0.05) return if (integer) "0$suffix" else "0.0$suffix"
    val sign = if (value > 0) "+" else "-"
    val magnitude = if (integer) {
        "${abs(value).roundToInt()}"
    } else {
        String.format("%.1f", abs(value))
    }
    return "$sign$magnitude$suffix"
}
