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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.ui.theme.CyanGlow
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.EmeraldGreen
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavyCard
import com.fearless.app.ui.theme.NavyCardElevated
import com.fearless.app.ui.theme.NavyDeep
import com.fearless.app.ui.theme.TextDark
import com.fearless.app.ui.theme.TextMuted
import com.fearless.app.ui.theme.TextWhite

@Composable
fun ModeSelectionScreen(
    onSelectWithWatch: () -> Unit,
    onSelectWithoutWatch: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .padding(horizontal = 22.dp, vertical = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Üst Başlık & FearLess İntro
        Text(
            text = "FearLess",
            color = CyanPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Kullanım Modunu Seçin",
            color = TextWhite,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Uygulamayı nasıl kullanmak istediğinizi belirleyin. Dilediğiniz zaman ayarlardan değiştirebilirsiniz.",
            color = TextMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 10.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // MOD 1: AKILLI SAATLİ MOD (2 GÜNLÜK TEST)
        ModeCard(
            title = "Akıllı Saatli Mod",
            badge = "Akıllı Saat (BLE)",
            subtitle = "2 Günlük Kapsamlı Fobi Testi & Biofeedback",
            description = "Akıllı saat kalp ritmi takibiyle tüm 9 fobi 2 gün boyunca arka planda otomatik denenir ve nabız tepkileriniz bilimsel olarak analiz edilir.",
            features = listOf(
                "Tüm fobiler 2 gün boyunca her 5 dakikada bir denenir",
                "Uyaranlar köşelerden gizlice çıkar ve yavaşça gezinir (30-60 sn)",
                "Saat nabzınızı ölçerek korku seviyenizi ve hangi fobilerden etkilendiğinizi belirler",
                "Nabız sakinleşince fotoğraf otomatik seviye atlar"
            ),
            icon = Icons.Default.Watch,
            isPrimary = true,
            buttonText = "2 Günlük Testi Başlat (Saatli)",
            onClick = onSelectWithWatch
        )

        Spacer(modifier = Modifier.height(22.dp))

        // MOD 2: SAATSİZ MOD (MANUEL FOBİ SEÇİMİ)
        ModeCard(
            title = "Saatsiz Mod",
            badge = "Manuel Maruziyet",
            subtitle = "Kendi Fobilerini Seçerek İlerle",
            description = "Akıllı saat olmadan çalışmak istediğiniz fobileri doğrudan seçin. İstediğiniz zaman fobilerinizi değiştirebilirsiniz.",
            features = listOf(
                "İstediğiniz fobileri (örümcek, yılan, karanlık vb.) anında seçin",
                "Sonradan fobilerinizi dilediğiniz zaman güncelleyin",
                "Kendi hızınızda görevleri ve kademeli seviyeleri tamamlayın",
                "İsteğe bağlı ekran üstü uyaran desteği"
            ),
            icon = Icons.Default.PhoneAndroid,
            isPrimary = false,
            buttonText = "Fobilerimi Seçerek Başla",
            onClick = onSelectWithoutWatch
        )

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun ModeCard(
    title: String,
    badge: String,
    subtitle: String,
    description: String,
    features: List<String>,
    icon: ImageVector,
    isPrimary: Boolean,
    buttonText: String,
    onClick: () -> Unit
) {
    val borderColor = if (isPrimary) CyanPrimary else NavyBorder
    val containerBg = if (isPrimary) NavyCardElevated else NavyCard

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(containerBg, RoundedCornerShape(22.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(if (isPrimary) CyanPrimary.copy(alpha = 0.18f) else NavyBorder.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isPrimary) CyanPrimary else TextWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            if (isPrimary) CyanPrimary.copy(alpha = 0.15f) else NavyBorder.copy(alpha = 0.25f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badge,
                        color = if (isPrimary) CyanPrimary else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                color = TextWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                color = if (isPrimary) CyanGlow else CyanPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                color = TextMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                features.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isPrimary) EmeraldGreen else CyanPrimary,
                            modifier = Modifier
                                .size(16.dp)
                                .padding(top = 2.dp)
                        )
                        Text(
                            text = feature,
                            color = TextWhite.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPrimary) CyanPrimary else NavyBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = if (isPrimary) TextDark else TextWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = buttonText,
                    color = if (isPrimary) TextDark else TextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
