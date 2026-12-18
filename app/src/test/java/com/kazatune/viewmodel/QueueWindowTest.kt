package com.kazatune.viewmodel

import com.maxrave.domain.data.model.browse.album.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QueueWindowTest {

    private fun fakeTrack(id: String) = Track(
        album = null,
        artists = null,
        duration = null,
        durationSeconds = 180,
        isAvailable = true,
        isExplicit = false,
        likeStatus = null,
        thumbnails = null,
        title = "Track $id",
        videoId = id,
        videoType = null,
        category = null,
        feedbackTokens = null,
        resultType = null,
        year = null
    )

    @Test
    fun `enforceQueueLimit leaves queues at or under 30 unchanged`() {
        val list = (0 until 30).map { fakeTrack("v$it") }
        val result = enforceQueueLimit(list, 12)
        assertEquals(30, result.tracks.size)
        assertEquals(12, result.currentIndex)
    }

    @Test
    fun `enforceQueueLimit trims oldest history first while preserving recent past and active track`() {
        val list = (0 until 36).map { fakeTrack("v$it") }
        val result = enforceQueueLimit(list, 20)
        assertEquals(30, result.tracks.size)
        assertEquals("v6", result.tracks.first().videoId)
        assertEquals("v20", result.tracks[result.currentIndex].videoId)
        assertTrue(result.currentIndex >= 5)
    }

    @Test
    fun `enforceQueueLimit preserves at least 5 past tracks when tail also overflows`() {
        val list = (0 until 45).map { fakeTrack("v$it") }
        val result = enforceQueueLimit(list, 10)
        assertEquals(30, result.tracks.size)
        assertEquals(5, result.currentIndex)
        assertEquals("v10", result.tracks[result.currentIndex].videoId)
        assertEquals("v5", result.tracks.first().videoId)
    }

    @Test
    fun `appendTrackWithLimit deduplicates and keeps newly queued track inside 30 limit`() {
        val full = (0 until 30).map { fakeTrack("v$it") }
        val appended = fakeTrack("added")

        val fromZero = appendTrackWithLimit(full, 0, appended)
        assertEquals(30, fromZero.tracks.size)
        assertEquals(0, fromZero.currentIndex)
        assertEquals("added", fromZero.tracks.last().videoId)

        val fromMid = appendTrackWithLimit(full, 8, appended)
        assertEquals(30, fromMid.tracks.size)
        assertEquals(7, fromMid.currentIndex)
        assertEquals("v8", fromMid.tracks[fromMid.currentIndex].videoId)
        assertEquals("added", fromMid.tracks.last().videoId)

        val moveDuplicate = appendTrackWithLimit(full, 8, fakeTrack("v2"))
        assertEquals(30, moveDuplicate.tracks.size)
        assertEquals(7, moveDuplicate.currentIndex)
        assertEquals("v2", moveDuplicate.tracks.last().videoId)
        assertEquals("v8", moveDuplicate.tracks[moveDuplicate.currentIndex].videoId)
    }

    @Test
    fun `restoreUnshuffledQueue preserves tracks added while shuffled`() {
        val snapshot = listOf("a", "b", "c").map { fakeTrack(it) }
        val shuffledWithAddition = listOf("b", "c", "a", "queued").map { fakeTrack(it) }

        val restored = restoreUnshuffledQueue(snapshot, shuffledWithAddition, fakeTrack("b"))
        assertEquals(listOf("a", "b", "c", "queued"), restored.tracks.map { it.videoId })
        assertEquals(1, restored.currentIndex)
    }

    @Test
    fun `clearUpcomingIndices terminates in bounded descending steps when removal is deferred`() {
        val deferredList = mutableListOf("active", "next1", "next2")
        val pendingRemovals = mutableListOf<Int>()

        clearUpcomingIndices(
            itemCount = deferredList.size,
            currentMediaItemIndex = 0,
            removeAt = { idx -> pendingRemovals.add(idx) }
        )

        assertEquals(listOf(2, 1), pendingRemovals)
        pendingRemovals.forEach { deferredList.removeAt(it) }
        assertEquals(listOf("active"), deferredList)
    }
}
