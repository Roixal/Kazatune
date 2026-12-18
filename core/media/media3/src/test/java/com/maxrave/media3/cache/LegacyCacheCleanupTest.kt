package com.maxrave.media3.cache

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class LegacyCacheCleanupTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `normalizeSongCacheLimitMb caps unset or unlimited values to default`() {
        assertEquals(DEFAULT_SONG_CACHE_MB, normalizeSongCacheLimitMb(-1))
        assertEquals(DEFAULT_SONG_CACHE_MB, normalizeSongCacheLimitMb(0))
        assertEquals(256, normalizeSongCacheLimitMb(256))
        assertEquals(1024, normalizeSongCacheLimitMb(1024))
    }

    @Test
    fun `cleanupLegacyUserCaches deletes old caches and stale apks while preserving downloads and prefs`() {
        val filesDir = tempFolder.newFolder("files")
        val cacheDir = tempFolder.newFolder("cache")
        val now = 1_000_000_000L

        val legacyExo = File(filesDir, "exoplayer").apply { mkdirs() }
        File(legacyExo, "old_stream.exo").writeBytes(ByteArray(2048))

        val legacyCanvas = File(filesDir, "spotifyCanvas").apply { mkdirs() }
        File(legacyCanvas, "old_canvas.mp4").writeBytes(ByteArray(1024))

        val downloads = File(filesDir, "download").apply { mkdirs() }
        val savedTrack = File(downloads, "downloaded_track.exo").apply { writeBytes(ByteArray(4096)) }

        val datastore = File(filesDir, "datastore").apply { mkdirs() }
        val prefs = File(datastore, "settings.preferences_pb").apply { writeText("likes_and_prefs") }

        val updatesDir = File(cacheDir, "updates").apply { mkdirs() }
        val staleApk = File(updatesDir, "old.apk").apply {
            writeBytes(ByteArray(512))
            setLastModified(now - 600_000L)
        }
        val activeDownload = File(updatesDir, "active.apk.download").apply {
            writeBytes(ByteArray(256))
            setLastModified(now - 1_000L)
        }

        val reclaimed = cleanupLegacyUserCaches(filesDir = filesDir, cacheDir = cacheDir, nowMs = now)

        assertEquals(2048L + 1024L + 512L, reclaimed)
        assertFalse(legacyExo.exists())
        assertFalse(legacyCanvas.exists())
        assertFalse(staleApk.exists())
        assertTrue(activeDownload.exists())
        assertTrue(savedTrack.exists())
        assertTrue(prefs.exists())
    }
}
