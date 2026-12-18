package com.kazatune.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsEqualizerTest {

    @Test
    fun `computeBoostedEqBands does not compound across repeated bass slider changes`() {
        val base = PRESET_FLAT
        val (boostedOnce, preampOnce) = SettingsViewModel.computeBoostedEqBands(base, 0.5f)
        val (boostedFull, preampFull) = SettingsViewModel.computeBoostedEqBands(base, 1.0f)
        val (returnedZero, preampZero) = SettingsViewModel.computeBoostedEqBands(base, 0.0f)

        assertEquals(3.0f, boostedOnce[0], 0.001f)
        assertEquals(2.25f, boostedOnce[1], 0.001f)
        assertEquals(-3.0f, preampOnce, 0.001f)

        assertEquals(6.0f, boostedFull[0], 0.001f)
        assertEquals(4.5f, boostedFull[1], 0.001f)
        assertEquals(-6.0f, preampFull, 0.001f)

        assertEquals(PRESET_FLAT, returnedZero)
        assertEquals(0f, preampZero, 0.001f)
    }
}
