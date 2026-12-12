package com.kazatune.desktop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GestureControlTest {
    @Test
    fun rejectsLowConfidenceEvents() {
        val router = GestureActionRouter(minimumConfidence = 0.8f)

        assertNull(router.route(HandGestureEvent(HandSign.OPEN_BROWSER, confidence = 0.79f)))
        assertNull(router.route(HandGestureEvent(HandSign.OPEN_BROWSER, confidence = Float.NaN)))
    }

    @Test
    fun mapsSignsToBrowserActionsAndAppliesCooldown() {
        var now = 1_000L
        val router = GestureActionRouter(cooldownMillis = 500L, nowMillis = { now })

        assertEquals(
            GestureAction.OPEN_BROWSER,
            router.route(HandGestureEvent(HandSign.OPEN_BROWSER, confidence = 0.95f)),
        )
        assertNull(router.route(HandGestureEvent(HandSign.SWIPE_LEFT, confidence = 0.95f)))

        now += 500L
        assertEquals(
            GestureAction.NEXT_TILE,
            router.route(HandGestureEvent(HandSign.SWIPE_LEFT, confidence = 0.95f)),
        )
    }
}
