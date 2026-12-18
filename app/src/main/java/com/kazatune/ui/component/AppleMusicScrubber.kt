package com.kazatune.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazatune.ui.theme.DinProFamily
import java.util.Locale
import kotlin.math.abs

private const val DEFAULT_FALLBACK_DURATION_MS = 180_000L

internal fun resolveScrubberDurationMs(
    totalDurationMs: Long,
    fallbackDurationSeconds: Int?
): Long = when {
    totalDurationMs > 0L -> totalDurationMs
    (fallbackDurationSeconds ?: 0) > 0 -> (fallbackDurationSeconds ?: 0) * 1000L
    else -> DEFAULT_FALLBACK_DURATION_MS
}

internal fun scrubberProgressFraction(positionMs: Long, durationMs: Long): Float {
    if (durationMs <= 0L) return 0f
    return (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}

internal fun scrubberSeekPositionMs(fraction: Float, durationMs: Long): Long {
    if (durationMs <= 0L) return 0L
    return (fraction.coerceIn(0f, 1f) * durationMs).toLong()
}

internal fun formatScrubberTimeMs(millis: Long): String {
    val safeMillis = millis.coerceAtLeast(0L)
    val totalSeconds = safeMillis / 1000L
    val minutes = totalSeconds / 60L
    val remainingSeconds = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", minutes, remainingSeconds)
}

/**
 * Apple Music-style thumbless capsule scrubber that swells smoothly when touched or dragged
 * and renders tabular elapsed and remaining timestamps underneath.
 */
@Composable
fun AppleMusicScrubber(
    currentPositionMs: Long,
    totalDurationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    fallbackDurationSeconds: Int? = null,
    showRemainingTime: Boolean = true
) {
    val effectiveDurationMs = resolveScrubberDurationMs(totalDurationMs, fallbackDurationSeconds)
    val currentDurationMs by rememberUpdatedState(effectiveDurationMs)
    val currentOnSeek by rememberUpdatedState(onSeek)
    val haptic = LocalHapticFeedback.current

    var isPressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var trackWidthPx by remember { mutableFloatStateOf(1f) }

    val liveFraction = if (isDragging) {
        dragFraction
    } else {
        scrubberProgressFraction(currentPositionMs, effectiveDurationMs)
    }

    val isActive = isPressed || isDragging

    val trackHeight by animateDpAsState(
        targetValue = if (isActive) 11.dp else 7.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ScrubberTrackHeight"
    )
    val trackColor by animateColorAsState(
        targetValue = Color.White.copy(alpha = if (isActive) 0.34f else 0.24f),
        animationSpec = tween(durationMillis = 140),
        label = "ScrubberTrackColor"
    )
    val fillColor by animateColorAsState(
        targetValue = Color.White.copy(alpha = if (isActive) 1.0f else 0.78f),
        animationSpec = tween(durationMillis = 140),
        label = "ScrubberFillColor"
    )
    val labelColor by animateColorAsState(
        targetValue = Color.White.copy(alpha = if (isActive) 0.92f else 0.56f),
        animationSpec = tween(durationMillis = 140),
        label = "ScrubberLabelColor"
    )

    val displayedPositionMs = if (isDragging) {
        scrubberSeekPositionMs(dragFraction, effectiveDurationMs)
    } else {
        currentPositionMs.coerceIn(0L, effectiveDurationMs)
    }
    val remainingMs = (effectiveDurationMs - displayedPositionMs).coerceAtLeast(0L)

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .semantics {
                    contentDescription = "Playback progress"
                    progressBarRangeInfo = ProgressBarRangeInfo(liveFraction, 0f..1f)
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            tryAwaitRelease()
                            isPressed = false
                        },
                        onTap = { offset ->
                            val fraction = (offset.x / trackWidthPx).coerceIn(0f, 1f)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentOnSeek(scrubberSeekPositionMs(fraction, currentDurationMs))
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            dragFraction = (offset.x / trackWidthPx).coerceIn(0f, 1f)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val fraction = (change.position.x / trackWidthPx).coerceIn(0f, 1f)
                            if (abs(fraction - dragFraction) >= 0.02f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            dragFraction = fraction
                        },
                        onDragEnd = {
                            val targetMs = scrubberSeekPositionMs(dragFraction, currentDurationMs)
                            isDragging = false
                            currentOnSeek(targetMs)
                        },
                        onDragCancel = {
                            isDragging = false
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(trackColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(liveFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(fillColor)
                )
            }
        }

        val timeStyle = TextStyle(
            fontFamily = DinProFamily,
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            fontFeatureSettings = "tnum"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatScrubberTimeMs(displayedPositionMs),
                style = timeStyle
            )
            Text(
                text = if (showRemainingTime) {
                    "-${formatScrubberTimeMs(remainingMs)}"
                } else {
                    formatScrubberTimeMs(effectiveDurationMs)
                },
                style = timeStyle
            )
        }
    }
}
