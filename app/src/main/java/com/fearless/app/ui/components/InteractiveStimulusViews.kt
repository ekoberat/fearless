package com.fearless.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.R
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.data.model.StimulusLevel
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavySurface
import com.fearless.app.ui.theme.TextMuted

fun getPhobiaDrawable(phobiaType: PhobiaType, levelNumber: Int): Int {
    val safeLevel = levelNumber.coerceIn(1, 4)
    return when (phobiaType) {
        PhobiaType.SPIDER -> when (safeLevel) {
            1 -> R.drawable.phobia_spider_lvl1
            2 -> R.drawable.phobia_spider_lvl2
            3 -> R.drawable.phobia_spider_lvl3
            else -> R.drawable.phobia_spider_lvl4
        }
        PhobiaType.SNAKE -> when (safeLevel) {
            1 -> R.drawable.phobia_snake_lvl1
            2 -> R.drawable.phobia_snake_lvl2
            3 -> R.drawable.phobia_snake_lvl3
            else -> R.drawable.phobia_snake_lvl4
        }
        PhobiaType.DOG -> when (safeLevel) {
            1 -> R.drawable.phobia_dog_lvl1
            2 -> R.drawable.phobia_dog_lvl2
            3 -> R.drawable.phobia_dog_lvl3
            else -> R.drawable.phobia_dog_lvl4
        }
        PhobiaType.NEEDLE -> when (safeLevel) {
            1 -> R.drawable.phobia_needle_lvl1
            2 -> R.drawable.phobia_needle_lvl2
            3 -> R.drawable.phobia_needle_lvl3
            else -> R.drawable.phobia_needle_lvl4
        }
        PhobiaType.BLOOD -> when (safeLevel) {
            1 -> R.drawable.phobia_blood_lvl1
            2 -> R.drawable.phobia_blood_lvl2
            3 -> R.drawable.phobia_blood_lvl3
            else -> R.drawable.phobia_blood_lvl4
        }
        PhobiaType.HEIGHTS -> when (safeLevel) {
            1 -> R.drawable.phobia_heights_lvl1
            2 -> R.drawable.phobia_heights_lvl2
            3 -> R.drawable.phobia_heights_lvl3
            else -> R.drawable.phobia_heights_lvl4
        }
        PhobiaType.DARKNESS -> when (safeLevel) {
            1 -> R.drawable.phobia_darkness_lvl1
            2 -> R.drawable.phobia_darkness_lvl2
            3 -> R.drawable.phobia_darkness_lvl3
            else -> R.drawable.phobia_darkness_lvl4
        }
        PhobiaType.FLIGHT -> when (safeLevel) {
            1 -> R.drawable.phobia_flight_lvl1
            2 -> R.drawable.phobia_flight_lvl2
            3 -> R.drawable.phobia_flight_lvl3
            else -> R.drawable.phobia_flight_lvl4
        }
        PhobiaType.CLAUSTROPHOBIA -> when (safeLevel) {
            1 -> R.drawable.phobia_claustrophobia_lvl1
            2 -> R.drawable.phobia_claustrophobia_lvl2
            3 -> R.drawable.phobia_claustrophobia_lvl3
            else -> R.drawable.phobia_claustrophobia_lvl4
        }
    }
}

@Composable
fun PhobiaStimulusHost(
    phobiaType: PhobiaType,
    level: StimulusLevel,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(NavySurface, RoundedCornerShape(24.dp))
            .border(1.5.dp, NavyBorder, RoundedCornerShape(24.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        PhobiaPhotoInteractiveCanvas(phobiaType = phobiaType, level = level)
    }
}

@Composable
fun PhobiaPhotoInteractiveCanvas(
    phobiaType: PhobiaType,
    level: StimulusLevel
) {
    var userScale by remember { mutableFloatStateOf(1.0f) }
    var tapCounter by remember { mutableStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "stimulusMotion")
    val gentleFloat by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )

    val photoRes = getPhobiaDrawable(phobiaType, level.levelNumber)
    val baseSize = when (level.levelNumber) {
        1 -> 155.dp
        2 -> 175.dp
        3 -> 195.dp
        else -> 215.dp
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .size(baseSize * userScale)
                .clickable { tapCounter++ },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = photoRes),
                contentDescription = phobiaType.trName,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        translationY = if (level.levelNumber == 2) gentleFloat else 0f
                    )
            )
        }

        if (level.levelNumber >= 3) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                Text("Boyut:", color = TextMuted, fontSize = 11.sp)
                Slider(
                    value = userScale,
                    onValueChange = { userScale = it },
                    valueRange = 0.6f..1.4f,
                    colors = SliderDefaults.colors(thumbColor = CyanPrimary, activeTrackColor = CyanPrimary),
                    modifier = Modifier.weight(1f)
                )
                Text("%${(userScale * 100).toInt()}", color = CyanPrimary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun SpiderStimulusCanvas(level: StimulusLevel) {
    PhobiaPhotoInteractiveCanvas(phobiaType = PhobiaType.SPIDER, level = level)
}

@Composable
fun SnakeStimulusCanvas(level: StimulusLevel) {
    PhobiaPhotoInteractiveCanvas(phobiaType = PhobiaType.SNAKE, level = level)
}

@Composable
fun DarknessStimulusCanvas(level: StimulusLevel) {
    PhobiaPhotoInteractiveCanvas(phobiaType = PhobiaType.DARKNESS, level = level)
}

@Composable
fun HeightsStimulusCanvas(level: StimulusLevel) {
    PhobiaPhotoInteractiveCanvas(phobiaType = PhobiaType.HEIGHTS, level = level)
}

@Composable
fun ClaustrophobiaStimulusCanvas(level: StimulusLevel) {
    PhobiaPhotoInteractiveCanvas(phobiaType = PhobiaType.CLAUSTROPHOBIA, level = level)
}

@Composable
fun NeedleStimulusCanvas(level: StimulusLevel) {
    PhobiaPhotoInteractiveCanvas(phobiaType = PhobiaType.NEEDLE, level = level)
}

@Composable
fun BloodStimulusCanvas(level: StimulusLevel) {
    PhobiaPhotoInteractiveCanvas(phobiaType = PhobiaType.BLOOD, level = level)
}

@Composable
fun FlightStimulusCanvas(level: StimulusLevel) {
    PhobiaPhotoInteractiveCanvas(phobiaType = PhobiaType.FLIGHT, level = level)
}

@Composable
fun DogStimulusCanvas(level: StimulusLevel) {
    PhobiaPhotoInteractiveCanvas(phobiaType = PhobiaType.DOG, level = level)
}
