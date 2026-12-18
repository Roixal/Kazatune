package com.kazatune.ui.component

import org.junit.Assert.assertEquals
import org.junit.Test

class AppleMusicScrubberMathTest {

    @Test
    fun `resolveScrubberDurationMs prefers positive total duration`() {
        assertEquals(245_000L, resolveScrubberDurationMs(245_000L, 120))
    }

    @Test
    fun `resolveScrubberDurationMs falls back to track seconds when total missing`() {
        assertEquals(195_000L, resolveScrubberDurationMs(0L, 195))
    }

    @Test
    fun `resolveScrubberDurationMs uses default when both missing`() {
        assertEquals(180_000L, resolveScrubberDurationMs(0L, null))
        assertEquals(180_000L, resolveScrubberDurationMs(-5L, 0))
    }

    @Test
    fun `scrubberProgressFraction and seek handle boundaries cleanly`() {
        assertEquals(0f, scrubberProgressFraction(10_000L, 0L), 0.0001f)
        assertEquals(0f, scrubberProgressFraction(-500L, 100_000L), 0.0001f)
        assertEquals(1f, scrubberProgressFraction(150_000L, 100_000L), 0.0001f)
        assertEquals(50_000L, scrubberSeekPositionMs(0.5f, 100_000L))
        assertEquals(0L, scrubberSeekPositionMs(-0.2f, 100_000L))
        assertEquals(100_000L, scrubberSeekPositionMs(1.4f, 100_000L))
    }

    @Test
    fun `formatScrubberTimeMs pads seconds and clamps negatives`() {
        assertEquals("0:00", formatScrubberTimeMs(-1_000L))
        assertEquals("0:05", formatScrubberTimeMs(5_400L))
        assertEquals("3:09", formatScrubberTimeMs(189_000L))
    }
}
