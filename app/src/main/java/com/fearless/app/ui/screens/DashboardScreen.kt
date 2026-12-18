package com.fearless.app.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterNone
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.R
import com.fearless.app.data.model.AppMode
import com.fearless.app.data.model.HeartRateData
import com.fearless.app.data.model.Phobia
import com.fearless.app.data.model.SmartwatchConnectionState
import com.fearless.app.ui.theme.AlertRed
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.EmeraldGreen
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavyCard
import com.fearless.app.ui.theme.NavyCardElevated
import com.fearless.app.ui.theme.NavyDeep
import com.fearless.app.ui.theme.NavySurface
import com.fearless.app.ui.theme.TextMuted
import com.fearless.app.ui.theme.TextWhite

@Composable
fun DashboardScreen(
    phobias: List<Phobia>,
    heartRateData: HeartRateData,
    appMode: AppMode = AppMode.WITH_WATCH,
    language: String = "tr",
    onNavigateToAssessment: () -> Unit,
    onNavigateToSelection: () -> Unit,
    onNavigateToTask: (String) -> Unit,
    onNavigateToOverlay: () -> Unit,
    onNavigateToWatch: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToCompleted: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToModeSelection: () -> Unit = {}
) {
    val isEn = language == "en"
    val activePhobias = phobias.filter { it.isSelected && !it.isCompleted }
    val completedCount = phobias.count { it.isCompleted }
    val totalSessions = phobias.sumOf { it.completedTasksCount }
    val isLiveWatchConnected = heartRateData.connectionState == SmartwatchConnectionState.CONNECTED
    val isWatchMode = appMode != AppMode.WITHOUT_WATCH

    var showSummaryDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(22.dp))

        // Sade Üst Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_fearless_logo),
                    contentDescription = "FearLess",
                    modifier = Modifier.size(34.dp)
                )
                Column {
                    Text(
                        text = "FearLess",
                        color = TextWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isWatchMode) {
                            if (isEn) "Watch Mode" else "Saatli Mod"
                        } else {
                            if (isEn) "Watchless Mode" else "Saatsiz Mod"
                        },
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(NavyCard)
                    .border(1.dp, NavyBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = if (isEn) "Settings" else "Ayarlar",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isWatchMode) {
            // Kompakt Nabız & Saat Satırı (Sadece Saatli Modda)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavyCard)
                    .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                    .clickable { onNavigateToWatch() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = if (isLiveWatchConnected) AlertRed else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (heartRateData.currentBpm > 0) "${heartRateData.currentBpm} BPM" else "— BPM",
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (isLiveWatchConnected) EmeraldGreen else TextMuted, CircleShape)
                    )
                    Text(
                        text = if (isLiveWatchConnected) {
                            if (isEn) "Connected" else "Saat Bağlı"
                        } else {
                            if (isEn) "Connect Watch" else "Saat Bağla"
                        },
                        color = if (isLiveWatchConnected) EmeraldGreen else TextMuted,
                        fontSize = 12.sp
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 48 Saatlik Test Kartı (Sadece Saatli Modda)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyCardElevated)
                    .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
                    .clickable { onNavigateToAssessment() }
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(NavySurface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (isEn) "48-Hour Assessment" else "48 Saatlik Test",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isEn) "Status & results" else "Test durumu ve sonuçlar",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            // Saatsiz Mod: Test aşaması yok, doğrudan Maruziyet ve 0-10 Korku Puanlama
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyCardElevated)
                    .border(1.dp, CyanPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .clickable {
                        val nextPhobia = activePhobias.firstOrNull() ?: phobias.firstOrNull()
                        if (nextPhobia != null) {
                            onNavigateToTask(nextPhobia.type.name)
                        } else {
                            onNavigateToSelection()
                        }
                    }
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(NavySurface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (isEn) "Start Exposure" else "Maruziyete Başla",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isEn) "0-4 Normal • 4-7 Scared • 7-10 High" else "0-4 Normal • 4-7 Korkmuş • 7-10 Yüksek",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Küçük Butonlar Grid'i (Tıklayınca ilgili bilgiler açılır)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompactHomeButton(
                icon = Icons.Default.List,
                title = if (isEn) "Phobias" else "Fobilerim",
                subtitle = if (isEn) "${activePhobias.size} active" else "${activePhobias.size} aktif",
                onClick = onNavigateToSelection,
                modifier = Modifier.weight(1f)
            )
            CompactHomeButton(
                icon = Icons.Default.Tune,
                title = if (isEn) "Summary" else "Özet",
                subtitle = if (isEn) "$totalSessions sessions" else "$totalSessions oturum",
                onClick = { showSummaryDialog = true },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompactHomeButton(
                icon = Icons.AutoMirrored.Filled.ShowChart,
                title = if (isEn) "Progress" else "İlerleme",
                subtitle = if (isEn) "AI & Charts" else "AI Analiz & Grafik",
                onClick = onNavigateToAnalytics,
                modifier = Modifier.weight(1f)
            )
            CompactHomeButton(
                icon = Icons.Default.CheckCircle,
                title = if (isEn) "Completed" else "Bitenler",
                subtitle = if (isEn) "$completedCount phobias" else "$completedCount fobi",
                onClick = onNavigateToCompleted,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompactHomeButton(
                icon = Icons.Default.FilterNone,
                title = if (isEn) "Overlay" else "Uyaran",
                subtitle = if (isEn) "Display setup" else "Ekran ayarı",
                onClick = onNavigateToOverlay,
                modifier = Modifier.weight(1f)
            )
            CompactHomeButton(
                icon = Icons.Default.Watch,
                title = if (isEn) "Mode" else "Mod",
                subtitle = if (isEn) "Switch" else "Değiştir",
                onClick = onNavigateToModeSelection,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }

    // "Özet" butonuna tıklanınca açılan temiz bilgi penceresi
    if (showSummaryDialog) {
        AlertDialog(
            onDismissRequest = { showSummaryDialog = false },
            containerColor = NavyCard,
            titleContentColor = TextWhite,
            textContentColor = TextMuted,
            title = {
                Text(text = if (isEn) "Summary" else "Durum Özeti", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryRow(if (isEn) "Active Phobias" else "Aktif Fobiler", "${activePhobias.size}")
                    SummaryRow(if (isEn) "Total Sessions" else "Toplam Oturum", "$totalSessions")
                    SummaryRow(if (isEn) "Completed" else "Tamamlanan", "$completedCount")

                    if (activePhobias.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isEn) "Select to practice:" else "Çalışmak için seç:",
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        activePhobias.take(5).forEach { phobia ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NavySurface)
                                    .clickable {
                                        showSummaryDialog = false
                                        onNavigateToTask(phobia.type.name)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = phobia.type.displayName(isEn),
                                    color = TextWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isEn) "Lv. ${phobia.currentLevel}/4" else "Sv. ${phobia.currentLevel}/4",
                                        color = CyanPrimary,
                                        fontSize = 12.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = CyanPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSummaryDialog = false }) {
                    Text(if (isEn) "Close" else "Kapat", color = CyanPrimary)
                }
            }
        )
    }
}

@Composable
private fun CompactHomeButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NavyCard)
            .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CyanPrimary,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = title,
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextMuted, fontSize = 13.sp)
        Text(text = value, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
