package com.fearless.app.ui.screens

import android.content.Context
import android.content.Intent
import android.os.Build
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.data.model.OverlayConfig
import com.fearless.app.data.model.OverlayCornerPosition
import com.fearless.app.engine.FearlessAdaptiveDefaults
import com.fearless.app.service.OverlayPermissionHelper
import com.fearless.app.service.OverlayStimulusService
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

@Composable
fun OverlaySettingsScreen(
    currentConfig: OverlayConfig,
    onSaveConfig: (OverlayConfig) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(OverlayPermissionHelper.hasOverlayPermission(context)) }
    var isEnabled by remember { mutableStateOf(currentConfig.isEnabled) }
    var corner by remember { mutableStateOf(currentConfig.corner) }

    LaunchedEffect(Unit) {
        hasPermission = OverlayPermissionHelper.hasOverlayPermission(context)
    }

    fun applyAndSave(newEnabled: Boolean) {
        val updated = currentConfig.copy(
            isEnabled = newEnabled,
            corner = corner
        )
        onSaveConfig(updated)

        if (newEnabled && hasPermission) {
            val serviceIntent = Intent(context, OverlayStimulusService::class.java).apply {
                action = OverlayStimulusService.ACTION_UPDATE_CONFIG
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } else {
            val stopIntent = Intent(context, OverlayStimulusService::class.java).apply {
                action = OverlayStimulusService.ACTION_STOP_SERVICE
            }
            context.startService(stopIntent)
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
                    contentDescription = "Geri",
                    tint = TextWhite,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = "Ekran Üstü Uyaran Ayarları",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Otonom Biyo-Geri Bildirim Sistemi",
                    color = CyanPrimary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // PERMISSION STATUS CARD
        if (!hasPermission) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(18.dp))
                    .border(1.5.dp, AlertRed, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = AlertRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Android Ekran Üstü İzni Gerekli",
                            color = AlertRed,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "FearLess'in YouTube veya diğer uygulamaların üzerinde köşede şeffaf fotoğraf gösterebilmesi için sistem düzeyinde 'Diğer uygulamaların üzerinde göster' izni verilmelidir.",
                        color = TextWhite.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val intent = OverlayPermissionHelper.createOverlaySettingsIntent(context)
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = TextWhite)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sistem Ayarlarından İzin Ver", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(14.dp))
                    .border(1.dp, EmeraldGreen.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                    Text("Android Ekran Üstü İzni Verildi", color = EmeraldGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // MASTER TOGGLE
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(18.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Akıllı Ekran Üstü Uyaranı Aç",
                        color = TextWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEnabled) "Arka planda otonom çalışıyor" else "Şu an kapalı",
                        color = if (isEnabled) CyanPrimary else TextMuted,
                        fontSize = 12.sp
                    )
                }

                Switch(
                    checked = isEnabled && hasPermission,
                    onCheckedChange = { checked ->
                        if (!hasPermission) {
                            val intent = OverlayPermissionHelper.createOverlaySettingsIntent(context)
                            context.startActivity(intent)
                        } else {
                            isEnabled = checked
                            applyAndSave(checked)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextDark,
                        checkedTrackColor = CyanPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // TEST BUTTON: ŞİMDİ GÖSTER
        Button(
            onClick = {
                if (!hasPermission) {
                    val intent = OverlayPermissionHelper.createOverlaySettingsIntent(context)
                    context.startActivity(intent)
                } else {
                    applyAndSave(true)
                    val triggerIntent = Intent(context, OverlayStimulusService::class.java).apply {
                        action = OverlayStimulusService.ACTION_TRIGGER_NOW
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(triggerIntent)
                    } else {
                        context.startService(triggerIntent)
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = TextDark)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Hemen Test Et (Köşede Şeffaf Fotoğrafı Göster)", color = TextDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // OTONOM YÖNETİM BİLGİ PANELİ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(18.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Visibility, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
                    Text("Otonom Gösterim İlkeleri", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "• Uygulama Şekli Yok: Ekranda hiçbir pencere, menü veya buton görünmez. Yalnızca köşede %${(FearlessAdaptiveDefaults.PHOTO_TRANSPARENCY_ALPHA * 100).toInt()} şeffaflıkta fobi fotoğrafı süzülür.\n\n" +
                            "• Otomatik Fobi ve Aralık: Hangi fobinin çıkacağı ve aralıklar sistem tarafından yönetilir.\n\n" +
                            "• Nabza Göre Seviye Atlama: Akıllı saat bağlıyken nabzınız dengelenene kadar fotoğraf ekranda kalır. Nabız dengelendiğinde otomatik bir sonraki gerçekçilik seviyesine geçilir.",
                    color = TextWhite.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // SAAT BAĞLI OLMADIĞINDA SÜRE YAPILANDIRMASI KARTI (Kullanıcıya gösterilen rehber)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(18.dp))
                .border(1.dp, WarningAmber.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Code, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(20.dp))
                    Text("Saat Yoksa: Süre & Aralık Nereden Değişir?", color = WarningAmber, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "Saat bağlı değilken sistem şu anda rastgele ${FearlessAdaptiveDefaults.FALLBACK_STIMULUS_MIN_DURATION_SECONDS}–${FearlessAdaptiveDefaults.FALLBACK_STIMULUS_MAX_DURATION_SECONDS} saniye süre ve ${FearlessAdaptiveDefaults.FALLBACK_INTERVAL_MIN_MINUTES}–${FearlessAdaptiveDefaults.FALLBACK_INTERVAL_MAX_MINUTES} dakika aralık kullanmaktadır.\n\n" +
                            "Bu süreleri değiştirmek için:\n" +
                            "app/src/main/java/com/fearless/app/engine/FearlessAdaptiveDefaults.kt\n" +
                            "dosyasındaki sabitleri dilediğiniz gibi güncelleyebilirsiniz.",
                    color = TextWhite.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // KÖŞE KONUMU SEÇİMİ
        Text(
            text = "Şeffaf Fotoğrafın Köşe Konumu:",
            color = TextWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OverlayCornerPosition.values().forEach { pos ->
                val isSel = pos == corner
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (isSel) CyanPrimary else NavyCard, RoundedCornerShape(12.dp))
                        .border(1.dp, if (isSel) CyanPrimary else NavyBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            corner = pos
                            applyAndSave(isEnabled)
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pos.trLabel,
                        color = if (isSel) TextDark else TextWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
