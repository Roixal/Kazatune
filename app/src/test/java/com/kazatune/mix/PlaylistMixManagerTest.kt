package com.kazatune.mix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistMixManagerTest {

    @Test
    fun `toCamelotCode maps major and minor keys accurately`() {
        assertEquals("8B", PlaylistMixManager.toCamelotCode("C", "major"))
        assertEquals("8A", PlaylistMixManager.toCamelotCode("A", "minor"))
        assertEquals("11A", PlaylistMixManager.toCamelotCode("F#m", null))
        assertEquals("2B", PlaylistMixManager.toCamelotCode("Gb", "Major"))
        assertNull(PlaylistMixManager.toCamelotCode(" ", "major"))
        assertNull(PlaylistMixManager.toCamelotCode("H", "major"))
    }

    @Test
    fun `parseImportedMixedPlaylist parses valid json and rejects missing schema`() {
        assertNull(PlaylistMixManager.parseImportedMixedPlaylist("""{"title":"No Version"}""", "local_1"))

        val raw = """
            {
              "skim_mix_version": 1,
              "title": "Late Night Mix",
              "mix": {
                "mixEnabled": false,
                "preset": "CROSSFADE",
                "bars": 16,
                "djFilterEnabled": true,
                "pairOverrides": {
                  "a_b": {"preset": "OVERLAP", "bars": 4, "eqFilter": "OFF"}
                }
              },
              "tracks": [
                {"videoId": "abc", "title": "Midnight City", "artist": "M83"}
              ]
            }
        """.trimIndent()

        val parsed = PlaylistMixManager.parseImportedMixedPlaylist(raw, "local_42")
        assertNotNull(parsed)
        assertEquals("Late Night Mix", parsed!!.title)
        assertEquals(listOf("abc" to "Midnight City M83"), parsed.trackQueries)
        assertTrue(parsed.settings.mixEnabled)
        assertEquals(MixPreset.CROSSFADE, parsed.settings.preset)
        assertEquals(16, parsed.settings.bars)
        assertEquals(MixPreset.OVERLAP, parsed.settings.pairOverrides["a_b"]?.preset)
    }
}
