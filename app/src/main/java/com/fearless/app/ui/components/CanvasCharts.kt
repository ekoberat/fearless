package com.fearless.app.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.data.model.ExposureSession
import com.fearless.app.ui.theme.AlertRed
import com.fearless.app.ui.theme.CyanGlow
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.EmeraldGreen
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavyCard
import com.fearless.app.ui.theme.TextMuted
import com.fearless.app.ui.theme.TextWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HeartRateTrendChart(
    sessions: List<ExposureSession>,
    modifier: Modifier = Modifier
) {
    val displaySessions = sessions.takeLast(7).reversed()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(NavyCard, RoundedCornerShape(18.dp))
            .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Oturum Nabız Eğilimi",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Dinlenme ve pik nabız değişimi",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LegendItem(color = CyanPrimary, label = "Pik BPM")
                LegendItem(color = EmeraldGreen, label = "Baz BPM")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (displaySessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Henüz oturum kaydı bulunmuyor", color = TextMuted, fontSize = 13.sp)
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val width = size.width
                val height = size.height

                val minBpm = 50f
                val maxBpm = 120f
                val range = maxBpm - minBpm

                val count = displaySessions.size
                val stepX = if (count > 1) width / (count - 1) else width / 2

                // Horizontal grid lines
                for (i in 0..3) {
                    val y = height * (i / 3f)
                    drawLine(
                        color = NavyBorder.copy(alpha = 0.5f),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Peak BPM Path & Base BPM Path
                val peakPath = Path()
                val basePath = Path()

                displaySessions.forEachIndexed { index, session ->
                    val x = if (count > 1) index * stepX else width / 2
                    val peakY = height - ((session.peakBpm - minBpm) / range * height).coerceIn(0f, height)
                    val baseY = height - ((session.baselineBpm - minBpm) / range * height).coerceIn(0f, height)

                    if (index == 0) {
                        peakPath.moveTo(x, peakY)
                        basePath.moveTo(x, baseY)
                    } else {
                        val prevX = (index - 1) * stepX
                        val prevPeakY = height - ((displaySessions[index - 1].peakBpm - minBpm) / range * height).coerceIn(0f, height)
                        val prevBaseY = height - ((displaySessions[index - 1].baselineBpm - minBpm) / range * height).coerceIn(0f, height)

                        // Smooth Bézier curve
                        val cx = (prevX + x) / 2
                        peakPath.cubicTo(cx, prevPeakY, cx, peakY, x, peakY)
                        basePath.cubicTo(cx, prevBaseY, cx, baseY, x, baseY)
                    }

                    // Dots
                    drawCircle(color = CyanPrimary, radius = 4.dp.toPx(), center = Offset(x, peakY))
                    drawCircle(color = EmeraldGreen, radius = 3.5f.dp.toPx(), center = Offset(x, baseY))
                }

                drawPath(
                    path = peakPath,
                    color = CyanPrimary,
                    style = Stroke(width = 2.5f.dp.toPx(), cap = StrokeCap.Round)
                )

                drawPath(
                    path = basePath,
                    color = EmeraldGreen,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun FearScoreComparisonChart(
    sessions: List<ExposureSession>,
    modifier: Modifier = Modifier
) {
    val displaySessions = sessions.take(6).reversed()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(NavyCard, RoundedCornerShape(18.dp))
            .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
            .padding(18.dp)
    ) {
        Text(
            text = "Korku Puanı Seyri (0–10)",
            color = TextWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Oturumlar boyunca azalan öz-değerlendirme puanı",
            color = TextMuted,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (displaySessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Korku puanı grafiği için bir oturum tamamla", color = TextMuted, fontSize = 13.sp)
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                val width = size.width
                val height = size.height
                val barWidth = 24.dp.toPx()
                val count = displaySessions.size
                val step = width / count

                displaySessions.forEachIndexed { index, session ->
                    val x = index * step + (step - barWidth) / 2
                    val barHeight = (session.fearScore / 10f) * height
                    val y = height - barHeight

                    val color = when {
                        session.fearScore <= 3 -> EmeraldGreen
                        session.fearScore <= 6 -> CyanPrimary
                        else -> AlertRed
                    }

                    // Background track bar
                    drawRoundRect(
                        color = NavyBorder.copy(alpha = 0.4f),
                        topLeft = Offset(x, 0f),
                        size = androidx.compose.ui.geometry.Size(barWidth, height),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                    )

                    // Active score bar
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(color, color.copy(alpha = 0.6f))
                        ),
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                displaySessions.forEachIndexed { index, session ->
                    Text(
                        text = "O${index + 1}: ${session.fearScore}p",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(text = label, color = TextMuted, fontSize = 11.sp)
    }
}
