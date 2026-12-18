package com.kazatune.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazatune.ui.theme.DinProFamily
import com.kazatune.ui.theme.RessoAccent
import kotlin.math.PI
import kotlin.math.sin

/**
 * Audio-native waveform launch & loading indicator replacing generic spinners.
 */
@Composable
fun SkimWaveLoader(
    label: String? = null,
    modifier: Modifier = Modifier
) {
    val accent = RessoAccent
    val transition = rememberInfiniteTransition(label = "SkimWaveLoader")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WavePhase"
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "WaveGlow"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(84.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                // Soft ambient radial halo behind the equalizer bars
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = glowAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.5f
                    ),
                    radius = size.minDimension * 0.5f
                )

                val barCount = 5
                val barWidth = 5.dp.toPx()
                val gap = 6.dp.toPx()
                val totalWidth = barCount * barWidth + (barCount - 1) * gap
                val startX = (size.width - totalWidth) / 2f
                val maxBarHeight = 36.dp.toPx()
                val minBarHeight = 10.dp.toPx()

                for (i in 0 until barCount) {
                    val centerBias = 1f - kotlin.math.abs(i - 2) * 0.14f
                    val wave = ((sin(phase - i * 0.72f) + 1f) * 0.5f)
                    val h = (minBarHeight + (maxBarHeight - minBarHeight) * wave) * centerBias
                    val x = startX + i * (barWidth + gap)
                    val y = (size.height - h) / 2f
                    val barColor = lerp(Color.White.copy(alpha = 0.78f), accent, wave * 0.65f)
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            }
        }

        if (!label.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontFamily = DinProFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xBBFFFFFF)
            )
        }
    }
}

/**
 * Compact inline waveform indicator for small status pills (e.g., feed refresh).
 */
@Composable
fun SkimWaveIndicator(
    modifier: Modifier = Modifier
) {
    val accent = RessoAccent
    val transition = rememberInfiniteTransition(label = "SkimWaveInline")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "InlineWavePhase"
    )

    Canvas(modifier = modifier.size(20.dp)) {
        val barCount = 4
        val barWidth = 2.6.dp.toPx()
        val gap = 2.4.dp.toPx()
        val totalWidth = barCount * barWidth + (barCount - 1) * gap
        val startX = (size.width - totalWidth) / 2f
        val maxH = size.height * 0.85f
        val minH = size.height * 0.28f

        for (i in 0 until barCount) {
            val wave = ((sin(phase - i * 0.85f) + 1f) * 0.5f)
            val h = minH + (maxH - minH) * wave
            val x = startX + i * (barWidth + gap)
            val y = (size.height - h) / 2f
            drawRoundRect(
                color = lerp(Color.White.copy(alpha = 0.8f), accent, wave * 0.7f),
                topLeft = Offset(x, y),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
