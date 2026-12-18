package com.fearless.app.ui.screens

import android.content.Intent
import android.os.Build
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.data.model.AssessmentRecord
import com.fearless.app.data.model.HeartRateData
import com.fearless.app.data.model.Phobia
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.data.model.SmartwatchConnectionState
import com.fearless.app.engine.FearlessAdaptiveDefaults
import com.fearless.app.service.OverlayPermissionHelper
import com.fearless.app.service.OverlayStimulusService
import com.fearless.app.ui.components.getPhobiaDrawable
import com.fearless.app.ui.theme.AlertRed
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.EmeraldGreen
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavyCard
import com.fearless.app.ui.theme.NavyCardElevated
import com.fearless.app.ui.theme.NavyDeep
import com.fearless.app.ui.theme.NavySurface
import com.fearless.app.ui.theme.TextDark
import com.fearless.app.ui.theme.TextMuted
import com.fearless.app.ui.theme.TextWhite
import com.fearless.app.ui.theme.WarningAmber
import kotlinx.coroutines.delay

@Composable
fun AssessmentModeScreen(
    phobias: List<Phobia>,
    heartRateData: HeartRateData,
    isAssessmentActive: Boolean,
    assessmentStartTime: Long,
    assessmentRecords: Map<PhobiaType, AssessmentRecord>,
    currentPhobiaIndex: Int = 0,
    currentLevel: Int = 1,
    onStartAssessment: () -> Unit,
    onStopAssessment: () -> Unit,
    onNavigateToWatch: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var hasOverlayPermission by remember { mutableStateOf(OverlayPermissionHelper.hasOverlayPermission(context)) }
    var showPhobiaStatusDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            hasOverlayPermission = OverlayPermissionHelper.hasOverlayPermission(context)
            delay(1500)
        }
    }

    LaunchedEffect(isAssessmentActive) {
        while (isAssessmentActive) {
            delay(1000)
            currentTimeMillis = System.currentTimeMillis()
        }
    }

    val totalDurationMillis = FearlessAdaptiveDefaults.TWO_DAY_ASSESSMENT_MILLIS
    val elapsedMillis = if (assessmentStartTime > 0) (currentTimeMillis - assessmentStartTime).coerceAtLeast(0) else 0
    val remainingMillis = (totalDurationMillis - elapsedMillis).coerceAtLeast(0)

    val allTypes = PhobiaType.values()
    val perPhobiaMillis = FearlessAdaptiveDefaults.getPerPhobiaAssessmentMillis(allTypes.size)
    val allFinished = assessmentRecords.values.isNotEmpty() && assessmentRecords.values.all { it.isCompleted }
    val is48HoursCompleted = allFinished || (assessmentStartTime > 0 && remainingMillis <= 0L)

    val remainingHours = remainingMillis / (3600 * 1000)
    val remainingMinutes = (remainingMillis % (3600 * 1000)) / (60 * 1000)
    val remainingSeconds = (remainingMillis % (60 * 1000)) / 1000

    val progressPercent = if (totalDurationMillis > 0) {
        ((elapsedMillis.toFloat() / totalDurationMillis) * 100).coerceIn(0f, 100f)
    } else 0f

    val isWatchConnected = heartRateData.connectionState == SmartwatchConnectionState.CONNECTED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(18.dp))

        // Üst Çubuk
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                        contentDescription = "Geri",
                        tint = TextWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = if (is48HoursCompleted) "Test Tamamlandı" else "48 Saatlik Test",
                        color = TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (is48HoursCompleted) "Tetiklenen fobiler tedaviye alındı" else "Karışık sıra • Düşükten yükseğe",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .background(NavyCard, RoundedCornerShape(12.dp))
                    .border(1.dp, if (isWatchConnected) EmeraldGreen else NavyBorder, RoundedCornerShape(12.dp))
                    .clickable { onNavigateToWatch() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = if (isWatchConnected) AlertRed else TextMuted,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (heartRateData.currentBpm > 0) "${heartRateData.currentBpm} BPM" else "— BPM",
                        color = TextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (!hasOverlayPermission) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(14.dp))
                    .border(1.dp, AlertRed, RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = AlertRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Ekran Üstü İzni Gerekli",
                            color = AlertRed,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val intent = OverlayPermissionHelper.createOverlaySettingsIntent(context)
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Text(
                            text = "İzni Aç",
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        // 48 SAAT DOLMADIYSA SÜRE KARTI GÖSTERİLİR; DOLUNCA GİDER, YERİNE SAAT BAĞLANTISI GELİR
        if (!is48HoursCompleted) {
            val perPhobiaHours = perPhobiaMillis / (3600 * 1000)
            val perPhobiaMins = (perPhobiaMillis % (3600 * 1000)) / (60 * 1000)
            val completedPhobiaCount = assessmentRecords.values.count { it.isCompleted }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCardElevated, RoundedCornerShape(16.dp))
                    .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Column {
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
                                    .size(10.dp)
                                    .background(if (isAssessmentActive) EmeraldGreen else TextMuted, CircleShape)
                            )
                            Text(
                                text = if (isAssessmentActive) "Aktif" else "Beklemede",
                                color = if (isAssessmentActive) EmeraldGreen else TextMuted,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = "$completedPhobiaCount / ${allTypes.size} Tamamlandı",
                            color = CyanPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isAssessmentActive) {
                        val targetPhobiaName = allTypes.getOrNull(currentPhobiaIndex)?.trName ?: "—"

                        Text(
                            text = "${remainingHours}s ${remainingMinutes}d ${remainingSeconds}sn kaldı",
                            color = TextWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Son hedef: $targetPhobiaName • Sv. $currentLevel/4",
                            color = CyanPrimary,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(NavySurface, RoundedCornerShape(3.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressPercent / 100f)
                                    .height(6.dp)
                                    .background(CyanPrimary, RoundedCornerShape(3.dp))
                            )
                        }
                    } else {
                        Text(
                            text = "${allTypes.size} fobi • Fobi başı ${perPhobiaHours}s ${perPhobiaMins}d",
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Karışık sırada, Seviye 1'den 4'e artarak test edilir.",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isAssessmentActive) {
                            Button(
                                onClick = onStopAssessment,
                                colors = ButtonDefaults.buttonColors(containerColor = NavyCard),
                                border = androidx.compose.foundation.BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(imageVector = Icons.Default.StopCircle, contentDescription = null, tint = AlertRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Durdur", color = AlertRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (!hasOverlayPermission) {
                                        val intent = OverlayPermissionHelper.createOverlaySettingsIntent(context)
                                        context.startActivity(intent)
                                    } else {
                                        onStartAssessment()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Başlat", color = TextDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Button(
                            onClick = {
                                if (!hasOverlayPermission) {
                                    val intent = OverlayPermissionHelper.createOverlaySettingsIntent(context)
                                    context.startActivity(intent)
                                } else {
                                    val intent = Intent(context, OverlayStimulusService::class.java).apply {
                                        action = OverlayStimulusService.ACTION_TRIGGER_NOW
                                    }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        context.startForegroundService(intent)
                                    } else {
                                        context.startService(intent)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Şimdi Göster", color = TextDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        // SAAT BAĞLANTISI KARTI (Sürenin altında durur; 48 saat dolunca süre gider ve en üstte bu kalır)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NavyCard)
                .border(1.dp, if (isWatchConnected) EmeraldGreen else CyanPrimary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .clickable { onNavigateToWatch() }
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(NavySurface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Watch,
                            contentDescription = null,
                            tint = if (isWatchConnected) EmeraldGreen else CyanPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (isWatchConnected) "Saat Bağlı" else "Saat Bağlantısı Gerekli",
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isWatchConnected) {
                                "${heartRateData.deviceName} • ${if (heartRateData.currentBpm > 0) "${heartRateData.currentBpm} BPM" else "Hazır"}"
                            } else {
                                "Akıllı saati bağlamak için dokun"
                            },
                            color = if (isWatchConnected) EmeraldGreen else TextMuted,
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

        Spacer(modifier = Modifier.height(14.dp))

        // FOBİ DURUMLARI BUTONU (Tıklayınca durumlar açılır)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NavyCard)
                .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                .clickable { showPhobiaStatusDialog = true }
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Fobi Durumları",
                        color = TextWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    val triggeredCount = assessmentRecords.values.count { it.deltaBpm >= 7 }
                    Text(
                        text = "${allTypes.size} fobi • $triggeredCount tetiklenme tespit edildi",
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

        Spacer(modifier = Modifier.height(28.dp))
    }

    if (showPhobiaStatusDialog) {
        AlertDialog(
            onDismissRequest = { showPhobiaStatusDialog = false },
            containerColor = NavyCard,
            titleContentColor = TextWhite,
            title = {
                Text("Fobi Durumları", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allTypes.forEachIndexed { index, type ->
                        val record = assessmentRecords[type] ?: AssessmentRecord(phobiaType = type)
                        val isCurrent = isAssessmentActive && (index == currentPhobiaIndex)
                        AssessmentPhobiaCard(
                            phobiaType = type,
                            record = record,
                            perPhobiaQuotaMillis = perPhobiaMillis,
                            isCurrentTarget = isCurrent
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPhobiaStatusDialog = false }) {
                    Text("Kapat", color = CyanPrimary)
                }
            }
        )
    }
}

@Composable
private fun AssessmentPhobiaCard(
    phobiaType: PhobiaType,
    record: AssessmentRecord,
    perPhobiaQuotaMillis: Long,
    isCurrentTarget: Boolean
) {
    val isCompleted = record.isCompleted
    val elapsedMins = (record.elapsedMillis / 60_000L).toInt()
    val totalMins = (perPhobiaQuotaMillis / 60_000L).coerceAtLeast(1L).toInt()

    val (badgeText, badgeColor) = when {
        isCompleted -> "Bitti • +${record.deltaBpm} BPM" to EmeraldGreen
        isCurrentTarget -> "Sv. ${record.currentLevel}/4" to CyanPrimary
        record.exposuresCount > 0 -> "Sv. ${record.currentLevel}/4" to WarningAmber
        else -> "Bekliyor" to TextMuted
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavySurface, RoundedCornerShape(12.dp))
            .border(1.dp, if (isCurrentTarget) CyanPrimary else NavyBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val photoRes = getPhobiaDrawable(phobiaType, 1)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(NavyCard, CircleShape)
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = phobiaType.trName,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column {
                Text(
                    text = phobiaType.trName,
                    color = TextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${elapsedMins}/${totalMins} dk",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .background(badgeColor.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = badgeText,
                color = badgeColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
