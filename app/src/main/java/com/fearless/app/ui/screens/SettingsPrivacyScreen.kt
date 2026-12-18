package com.fearless.app.ui.screens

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
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.data.model.OverlayConfig
import com.fearless.app.ui.theme.AlertRed
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavyCard
import com.fearless.app.ui.theme.NavyDeep
import com.fearless.app.ui.theme.NavySurface
import com.fearless.app.ui.theme.TextDark
import com.fearless.app.ui.theme.TextMuted
import com.fearless.app.ui.theme.TextWhite
import com.fearless.app.ui.theme.WarningAmber

@Composable
fun SettingsPrivacyScreen(
    overlayConfig: OverlayConfig = OverlayConfig(),
    language: String = "tr",
    onChangeLanguage: (String) -> Unit = {},
    onUpdateOverlayConfig: (OverlayConfig) -> Unit = {},
    onExportCsv: () -> Unit = {},
    onExportJson: () -> Unit = {},
    onClearAllData: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val isEn = language == "en"
    var showConfirmDialog by remember { mutableStateOf(false) }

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
                    text = if (isEn) "Settings & Privacy" else "Ayarlar ve Gizlilik",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isEn) "Language, Data Export & Privacy" else "Dil, Veri Dışa Aktarım ve Gizlilik",
                    color = CyanPrimary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Language Selection Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(16.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isEn) "App Language / Dil" else "Uygulama Dili / Language",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LanguageOptionButton(
                        label = "Türkçe",
                        selected = !isEn,
                        onClick = { onChangeLanguage("tr") },
                        modifier = Modifier.weight(1f)
                    )
                    LanguageOptionButton(
                        label = "English",
                        selected = isEn,
                        onClick = { onChangeLanguage("en") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Gece Modu (DND) Kartı
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(16.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Nightlight,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = if (isEn) "Night Mode (DND)" else "Gece Modu (Rahatsız Etme)",
                            color = TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEn) {
                                "Silent between ${overlayConfig.dndStartHour}:00 - ${String.format("%02d", overlayConfig.dndEndHour)}:00"
                            } else {
                                "${overlayConfig.dndStartHour}:00 - ${String.format("%02d", overlayConfig.dndEndHour)}:00 arası sessiz"
                            },
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                Switch(
                    checked = overlayConfig.dndEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateOverlayConfig(overlayConfig.copy(dndEnabled = enabled))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyanPrimary,
                        checkedTrackColor = CyanPrimary.copy(alpha = 0.3f),
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = NavyBorder
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Research Data Export (CSV / JSON)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(16.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isEn) "Research Data Export" else "Deney Verisi Dışa Aktarım",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExportCsv,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(42.dp)
                    ) {
                        Text(if (isEn) "Export CSV" else "CSV Dışa Aktar", color = TextDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onExportJson,
                        colors = ButtonDefaults.buttonColors(containerColor = NavySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyanPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(42.dp)
                    ) {
                        Text(if (isEn) "Export JSON" else "JSON Dışa Aktar", color = CyanPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Privacy Policy Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(16.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isEn) "Local Data Privacy" else "Yerel Veri Gizliliği",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (isEn) {
                        "All fear scores, sessions, and heart rate readings stay strictly on this device. No health data is sent to external servers."
                    } else {
                        "Tüm korku puanları, oturumlar ve nabız verileri yalnızca bu cihazda saklanır. Harici sunuculara veri gönderilmez."
                    },
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Clinical Statement Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(16.dp))
                .border(1.dp, WarningAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isEn) "Medical Disclaimer" else "Tıbbi Sorumluluk Reddi",
                        color = WarningAmber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (isEn) {
                        "FearLess is not a medical device. For severe anxiety or panic disorders, please consult a licensed clinician."
                    } else {
                        "FearLess tıbbi bir cihaz değildir. Ciddi anksiyete ve panik durumlarında mutlaka bir uzmana danışınız."
                    },
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { showConfirmDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = AlertRed.copy(alpha = 0.15f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, AlertRed),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = AlertRed)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEn) "Reset All Data" else "Tüm Verileri Sıfırla",
                color = AlertRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = {
                    Text(
                        text = if (isEn) "Reset all data?" else "Tüm veriler silinsin mi?",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (isEn) {
                            "This will reset all phobia levels, sessions, and settings. This action cannot be undone."
                        } else {
                            "Tüm fobi seviyeleri, oturumlar ve ayarlar sıfırlanacaktır. Geri alınamaz."
                        },
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onClearAllData()
                            showConfirmDialog = false
                            onNavigateBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                    ) {
                        Text(if (isEn) "Yes, Reset" else "Evet, Sil", color = TextWhite)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDialog = false }) {
                        Text(if (isEn) "Cancel" else "İptal", color = TextWhite)
                    }
                },
                containerColor = NavyCard
            )
        }
    }
}

@Composable
private fun LanguageOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CyanPrimary else NavySurface)
            .border(1.dp, if (selected) CyanPrimary else NavyBorder, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) TextDark else TextWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
