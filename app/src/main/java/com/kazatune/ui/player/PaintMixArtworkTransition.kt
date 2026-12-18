package com.kazatune.ui.player

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.kazatune.ui.theme.RessoAccent
import kotlin.math.PI
import kotlin.math.sin

/**
 * 60fps vertical slide-wipe motion transition (GPU-only):
 * - Outgoing artwork slides upward into receding depth.
 * - Incoming artwork pushes smoothly up from the bottom edge with a trailing optical seam highlight.
 */
@Composable
fun PaintMixArtworkTransition(
    outgoingArtworkUrl: String?,
    incomingArtworkUrl: String?,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val smoothProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "VerticalTransitionProgress"
    )

    // Fast cubic ease-out push vertically from bottom -> top
    val pushRaw = (smoothProgress / 0.82f).coerceIn(0f, 1f)
    val easedPush = 1f - (1f - pushRaw) * (1f - pushRaw) * (1f - pushRaw)

    val outgoingAlpha = (1f - ((smoothProgress - 0.10f) / 0.78f).coerceIn(0f, 1f))
    val incomingAlpha = (smoothProgress / 0.35f).coerceIn(0f, 1f).let { t ->
        t * t * (3f - 2f * t)
    }
    val seamGlow = sin(pushRaw * PI).toFloat().coerceIn(0f, 1f)
    val accent = RessoAccent

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color(0xFF0A090F))
    ) {
        // 1. Outgoing artwork sliding up and receding cleanly
        if (outgoingAlpha > 0.01f && !outgoingArtworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = outgoingArtworkUrl,
                contentDescription = "Outgoing Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = outgoingAlpha
                        val scale = 1f - 0.08f * easedPush
                        scaleX = scale
                        scaleY = scale
                        translationY = -easedPush * size.height * 0.34f
                    }
            )
        }

        // 2. Incoming artwork sliding vertically upward from the bottom edge
        if (incomingAlpha > 0.01f && !incomingArtworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = incomingArtworkUrl,
                contentDescription = "Incoming Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = incomingAlpha
                        translationY = (1f - easedPush) * size.height
                        val settleScale = 1.04f - 0.04f * easedPush
                        scaleX = settleScale
                        scaleY = settleScale
                    }
            )
        }

        // 3. Vertical motion-graphics optical light band tracking the rising seam edge (pure GPU)
        if (seamGlow > 0.02f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val seamY = (1f - easedPush) * size.height
                val bandHalfHeight = size.height * 0.14f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accent.copy(alpha = seamGlow * 0.32f),
                            Color.White.copy(alpha = seamGlow * 0.24f),
                            accent.copy(alpha = seamGlow * 0.20f),
                            Color.Transparent
                        ),
                        startY = seamY - bandHalfHeight,
                        endY = seamY + bandHalfHeight
                    ),
                    topLeft = Offset(0f, seamY - bandHalfHeight),
                    size = Size(size.width, bandHalfHeight * 2f)
                )
            }
        }
    }
}
