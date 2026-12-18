package com.kazatune.viewmodel

import com.maxrave.domain.data.model.browse.album.Track

internal const val MAX_QUEUE_SIZE = 30
private const val MIN_KEPT_HISTORY = 5

internal data class CappedQueue(
    val tracks: List<Track>,
    val currentIndex: Int
)

/**
 * Keeps the active queue within [maxSize] tracks while preserving up to [MIN_KEPT_HISTORY]
 * listened/skipped tracks immediately before [currentIndex] so the user can swipe back or
 * tap them from Up Next. Excess oldest history is dropped before trimming the distant tail.
 */
internal fun enforceQueueLimit(
    tracks: List<Track>,
    currentIndex: Int,
    maxSize: Int = MAX_QUEUE_SIZE
): CappedQueue {
    if (tracks.isEmpty() || maxSize <= 0) return CappedQueue(emptyList(), 0)
    val safeIndex = currentIndex.coerceIn(0, tracks.lastIndex)
    if (tracks.size <= maxSize) return CappedQueue(tracks, safeIndex)

    val maxDropCount = (safeIndex - MIN_KEPT_HISTORY).coerceAtLeast(0)
    val startIndex = minOf(tracks.size - maxSize, maxDropCount)
    val sliced = tracks.subList(startIndex, startIndex + maxSize).toList()
    return CappedQueue(sliced, (safeIndex - startIndex).coerceIn(0, sliced.lastIndex))
}

/**
 * Appends [track] at the end of the queue without creating duplicate upcoming entries or
 * exceeding [maxSize], freeing one slot from the oldest played history first when full.
 */
internal fun appendTrackWithLimit(
    tracks: List<Track>,
    currentIndex: Int,
    track: Track,
    maxSize: Int = MAX_QUEUE_SIZE
): CappedQueue {
    if (tracks.isEmpty()) return CappedQueue(listOf(track), 0)
    val safeIndex = currentIndex.coerceIn(0, tracks.lastIndex)
    val activeId = tracks[safeIndex].videoId
    if (activeId == track.videoId) return CappedQueue(tracks, safeIndex)

    val deduplicated = tracks.filterIndexed { idx, existing ->
        idx == safeIndex || existing.videoId != track.videoId
    }
    val adjustedIndex = deduplicated.indexOfFirst { it.videoId == activeId }.coerceAtLeast(0)

    val prepared = if (deduplicated.size >= maxSize) {
        if (adjustedIndex > 0) {
            deduplicated.drop(1) to (adjustedIndex - 1)
        } else {
            deduplicated.dropLast(1) to adjustedIndex
        }
    } else {
        deduplicated to adjustedIndex
    }
    return enforceQueueLimit(prepared.first + track, prepared.second, maxSize)
}

/**
 * Restores [originalSnapshot] when Shuffle turns off while keeping any new tracks
 * queued during Shuffle, anchored around [currentTrack].
 */
internal fun restoreUnshuffledQueue(
    originalSnapshot: List<Track>,
    currentQueue: List<Track>,
    currentTrack: Track,
    maxSize: Int = MAX_QUEUE_SIZE
): CappedQueue {
    val snapshotIds = originalSnapshot.asSequence().map { it.videoId }.toHashSet()
    val additions = currentQueue.filter { it.videoId !in snapshotIds && it.videoId != currentTrack.videoId }
    val merged = (originalSnapshot + additions).distinctBy { it.videoId }
    val base = if (merged.any { it.videoId == currentTrack.videoId }) {
        merged
    } else {
        listOf(currentTrack) + merged
    }
    val idx = base.indexOfFirst { it.videoId == currentTrack.videoId }.coerceAtLeast(0)
    return enforceQueueLimit(base, idx, maxSize)
}

/**
 * Removes items after [currentMediaItemIndex] in bounded descending order so async player
 * adapters (whose [itemCount] does not shrink synchronously inside a loop) cannot hang or OOM.
 */
internal inline fun clearUpcomingIndices(
    itemCount: Int,
    currentMediaItemIndex: Int,
    removeAt: (Int) -> Unit
) {
    if (itemCount <= 1) return
    val keepUpTo = currentMediaItemIndex.coerceIn(0, itemCount - 1)
    for (index in (itemCount - 1) downTo (keepUpTo + 1)) {
        removeAt(index)
    }
}
