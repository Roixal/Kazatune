package com.kazatune.viewmodel

import com.maxrave.domain.data.entities.SongEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class TasteSummaryTest {

    private fun song(videoId: String, artists: List<String>) = SongEntity(
        videoId = videoId,
        artistName = artists,
        duration = "3:20",
        durationSeconds = 200,
        isAvailable = true,
        isExplicit = false,
        likeStatus = "LIKE",
        title = "Track $videoId",
        videoType = "ATV",
        category = null,
        resultType = null
    )

    @Test
    fun `summarizeLibrary handles empty library cleanly`() {
        val persona = TasteViewModel.summarizeLibrary(emptyList(), emptyList())

        assertEquals("New Library", persona.title)
        assertEquals(0, persona.totalSongsAnalyzed)
        assertEquals(0, persona.varietyScore)
        assertEquals(listOf("Liked" to 0, "Offline" to 0, "Artists" to 0), persona.libraryBreakdown)
    }

    @Test
    fun `summarizeLibrary deduplicates liked and downloaded tracks and ranks top artists`() {
        val shared = song("v1", listOf("Artist A"))
        val liked = listOf(shared, song("v2", listOf("Artist A")), song("v3", listOf("Artist B")))
        val downloaded = listOf(shared, song("v4", listOf("Artist C")), song("v5", listOf("Artist D")))

        val persona = TasteViewModel.summarizeLibrary(liked, downloaded)

        assertEquals(5, persona.totalSongsAnalyzed)
        assertEquals(listOf("Liked" to 3, "Offline" to 3, "Artists" to 4), persona.libraryBreakdown)
        assertEquals("Artist A" to 2, persona.topArtists.first())
        assertEquals(80, persona.varietyScore)
        assertEquals("Wide-Ranging Listener", persona.title)
    }
}
