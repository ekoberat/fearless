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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.ui.theme.AlertRed
import com.fearless.app.ui.theme.CyanGlow
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.EmeraldGreen
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavyCard
import com.fearless.app.ui.theme.TextMuted
import com.fearless.app.ui.theme.TextWhite
import com.fearless.app.ui.theme.WarningAmber

@Composable
fun FearRatingSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Bu görüntü sana ne kadar korku verdi?"
) {
    val description = when (value) {
        0 -> "0 • Tamamen Rahat ve Huzurlu"
        1, 2 -> "$value • Çok Hafif Farkındalık / Sakin"
        3, 4 -> "$value • Hafif Tedirginlik (Yönetilebilir)"
        5, 6 -> "$value • Belirgin Kaygı ve Gerginlik"
        7, 8 -> "$value • Yüksek Korku / Kalp Hızlanması"
        9, 10 -> "$value • Yoğun Korku / Durdurma İsteği"
        else -> "$value / 10"
    }

    val sliderColor: Color = when {
        value <= 2 -> EmeraldGreen
        value <= 4 -> CyanPrimary
        value <= 6 -> WarningAmber
        else -> AlertRed
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(NavyCard, RoundedCornerShape(18.dp))
            .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
            .padding(18.dp)
    ) {
        Text(
            text = title,
            color = TextWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Kendi hissini dürüstçe puanla. Doğru ya da yanlış bir cevap yoktur.",
            color = TextMuted,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = description,
                color = sliderColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$value/10",
                color = sliderColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..10f,
            steps = 9,
            colors = SliderDefaults.colors(
                thumbColor = sliderColor,
                activeTrackColor = sliderColor,
                inactiveTrackColor = NavyBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("0 (Yok)", color = TextMuted, fontSize = 11.sp)
            Text("5 (Orta)", color = TextMuted, fontSize = 11.sp)
            Text("10 (Aşırı)", color = TextMuted, fontSize = 11.sp)
        }
    }
}
