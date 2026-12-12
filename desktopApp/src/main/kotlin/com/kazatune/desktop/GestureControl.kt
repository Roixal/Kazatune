package com.kazatune.desktop

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

enum class HandSign {
    OPEN_BROWSER,
    CLOSE_BROWSER,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    SELECT,
}

data class HandGestureEvent(
    val sign: HandSign,
    val confidence: Float,
    val normalizedX: Float? = null,
    val normalizedY: Float? = null,
)

enum class GestureAction {
    OPEN_BROWSER,
    CLOSE_BROWSER,
    NEXT_TILE,
    PREVIOUS_TILE,
    SELECT_TILE,
}

interface HandGestureEngine {
    val events: Flow<HandGestureEvent>
    val previewFrame: StateFlow<ImageBitmap?>
    val pointer: StateFlow<HandPointer?>
    val isRunning: StateFlow<Boolean>
    val error: StateFlow<String?>

    suspend fun start()

    suspend fun stop()
}

data class HandPointer(
    val x: Float,
    val y: Float,
)

class GestureActionRouter(
    private val minimumConfidence: Float = 0.82f,
    private val cooldownMillis: Long = 700L,
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    private var lastActionAt = Long.MIN_VALUE

    fun route(event: HandGestureEvent): GestureAction? {
        if (!event.confidence.isFinite() || event.confidence !in minimumConfidence..1f) return null

        val now = nowMillis()
        if (lastActionAt != Long.MIN_VALUE && now - lastActionAt < cooldownMillis) return null

        val action =
            when (event.sign) {
                HandSign.OPEN_BROWSER -> GestureAction.OPEN_BROWSER
                HandSign.CLOSE_BROWSER -> GestureAction.CLOSE_BROWSER
                HandSign.SWIPE_LEFT -> GestureAction.NEXT_TILE
                HandSign.SWIPE_RIGHT -> GestureAction.PREVIOUS_TILE
                HandSign.SELECT -> GestureAction.SELECT_TILE
            }
        lastActionAt = now
        return action
    }
}
