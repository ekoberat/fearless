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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun OnboardingConsentScreen(
    onConsentAccepted: () -> Unit
) {
    var isConsentChecked by remember { mutableStateOf(false) }
    var isHeartRateAcknowledged by remember { mutableStateOf(false) }

    val canProceed = isConsentChecked && isHeartRateAcknowledged

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(NavyCard, CircleShape)
                    .border(1.dp, CyanPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column {
                Text(
                    text = "FearLess",
                    color = TextWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Bilgilendirilmiş Onam ve Güvenlik İlkeleri",
                    color = CyanPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Important Clinical Disclaimer Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(16.dp))
                .border(1.dp, WarningAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = WarningAmber,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Klinik Tedavi Yerine Geçmez",
                        color = WarningAmber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "FearLess, bireysel farkındalık ve kademeli maruz kalma pratikleri sunan bir öz-yardım aracıdır. Tıbbi teşhis veya profesyonel psikoterapi yerine geçmez.",
                        color = TextWhite.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Principles Cards
        PrincipleItem(
            icon = Icons.Default.Security,
            title = "Kontrol Tamamen Sende",
            description = "Tüm testleri ve görevleri dilediğin an durdurabilir, ara verebilir veya önceki daha kolay seviyeye anında dönebilirsin."
        )

        Spacer(modifier = Modifier.height(12.dp))

        PrincipleItem(
            icon = Icons.Default.Favorite,
            title = "Kalp Atım Hızı ve Sağlık Verileri",
            description = "Akıllı saatinizden alınan nabız verileri yalnızca uyarana verdiğiniz anlık fizyolojik tepkileri görselleştirmek ve sakinleşme hızınızı takip etmek için kullanılır. Veriler cihazınızda yerel olarak saklanır."
        )

        Spacer(modifier = Modifier.height(12.dp))

        PrincipleItem(
            icon = Icons.Default.Check,
            title = "Kademeli ve Nazik İlerleme",
            description = "Asla ani veya beklenmedik korkutucu içerikler gösterilmez. Tüm uyaranlar en basit stilize çizimlerle başlar ve seviyeler onayınızla ilerler."
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Checkboxes
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavySurface, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isConsentChecked,
                        onCheckedChange = { isConsentChecked = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = CyanPrimary,
                            checkmarkColor = TextDark,
                            uncheckedColor = NavyBorder
                        )
                    )
                    Text(
                        text = "Uygulamanın tıbbi bir tedavi olmadığını anladım ve kendi isteğimle devam ediyorum.",
                        color = TextWhite,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isHeartRateAcknowledged,
                        onCheckedChange = { isHeartRateAcknowledged = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = CyanPrimary,
                            checkmarkColor = TextDark,
                            uncheckedColor = NavyBorder
                        )
                    )
                    Text(
                        text = "Kalp atım hızı verilerimin oturum takibinde kullanılmasını onaylıyorum.",
                        color = TextWhite,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Proceed Button
        Button(
            onClick = onConsentAccepted,
            enabled = canProceed,
            colors = ButtonDefaults.buttonColors(
                containerColor = CyanPrimary,
                disabledContainerColor = NavyBorder
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "FearLess'e Başla",
                color = if (canProceed) TextDark else TextMuted,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun PrincipleItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyCard, RoundedCornerShape(16.dp))
            .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(NavySurface, CircleShape)
                    .border(1.dp, CyanPrimary.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
