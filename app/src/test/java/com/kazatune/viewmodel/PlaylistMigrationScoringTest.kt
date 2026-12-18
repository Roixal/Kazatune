package com.kazatune.viewmodel

import com.kazatune.migration.MigrationState
import com.kazatune.migration.PlaylistMigrationManager
import com.maxrave.domain.data.model.searchResult.songs.Artist
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistMigrationScoringTest {

    private fun song(title: String, artist: String, durationSeconds: Int? = 200) = SongsResult(
        album = null,
        artists = listOf(Artist(id = null, name = artist)),
        category = null,
        duration = null,
        durationSeconds = durationSeconds,
        feedbackTokens = null,
        isExplicit = false,
        resultType = null,
        thumbnails = null,
        title = title,
        videoId = "id_$title",
        videoType = null,
        year = "2020"
    )

    @Test
    fun `scoreCandidate prefers exact artist and duration over karaoke cover`() {
        val target = PlaylistMigrationManager.TrackQuery(
            title = "Blinding Lights",
            artist = "The Weeknd",
            durationSec = 200
        )
        val original = song("Blinding Lights", "The Weeknd", durationSeconds = 201)
        val karaoke = song("Blinding Lights (Karaoke Version)", "Cover Band", durationSeconds = 201)

        val originalScore = PlaylistMigrationViewModel.scoreCandidate(original, target)
        val karaokeScore = PlaylistMigrationViewModel.scoreCandidate(karaoke, target)

        assertTrue("Expected original ($originalScore) > karaoke ($karaokeScore)", originalScore > karaokeScore)
        assertTrue("Expected original score >= 35, was $originalScore", originalScore >= 35)
        assertTrue("Expected karaoke score < 35, was $karaokeScore", karaokeScore < 35)
    }

    @Test
    fun `extractTrustedSpotifyUrl rejects non-https and spoofed hosts`() {
        assertNull(PlaylistMigrationViewModel.extractTrustedSpotifyUrl("http://127.0.0.1:8080/?spotify.link"))
        assertNull(PlaylistMigrationViewModel.extractTrustedSpotifyUrl("https://evil.com/spotify.link/abc"))
        assertNull(PlaylistMigrationViewModel.extractTrustedSpotifyUrl("http://open.spotify.com/playlist/123"))
        assertEquals(
            "https://open.spotify.com/playlist/37i9dQZF1DXcBWIGoYBM5M",
            PlaylistMigrationViewModel.extractTrustedSpotifyUrl("https://open.spotify.com/playlist/37i9dQZF1DXcBWIGoYBM5M")
        )
        assertEquals(
            "https://spotify.link/abcd1234",
            PlaylistMigrationViewModel.extractTrustedSpotifyUrl("https://spotify.link/abcd1234")
        )
    }

    @Test
    fun `migrationState models progress and cancellation cleanly`() {
        val processing = MigrationState.Processing(
            playlistName = "Road Trip",
            progress = "Matching \"Blinding Lights\"...",
            current = 3,
            total = 10
        )
        assertEquals(3, processing.current)
        assertEquals(10, processing.total)
        val cancelled: MigrationState = MigrationState.Cancelled
        assertTrue(cancelled is MigrationState.Cancelled)
    }
}
