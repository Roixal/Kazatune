package com.kazatune.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.repository.HomeRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

data class TastePersona(
    val title: String,
    val subtitle: String,
    val description: String,
    val libraryBreakdown: List<Pair<String, Int>>,
    val topArtists: List<Pair<String, Int>>,
    val totalSongsAnalyzed: Int,
    val varietyScore: Int
)

sealed interface TasteState {
    data object Loading : TasteState
    data class Ready(
        val persona: TastePersona,
        val recommendations: List<Track>
    ) : TasteState
}

/**
 * On-Device Listening Profile & Recommendation Builder.
 *
 * Summarizes saved and downloaded tracks directly from Room and fetches
 * related track recommendations without fake genre heuristics or external AI keys.
 */
class TasteViewModel(
    private val songRepository: SongRepository,
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _tasteState = MutableStateFlow<TasteState>(TasteState.Loading)
    val tasteState: StateFlow<TasteState> = _tasteState.asStateFlow()

    init {
        analyzeTaste()
    }

    fun analyzeTaste() {
        _tasteState.value = TasteState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            var fallbackPersona: TastePersona? = null
            try {
                val likedSongs = songRepository.getLikedSongs().firstOrNull() ?: emptyList()
                val downloadedSongs = songRepository.getDownloadedSongs().firstOrNull() ?: emptyList()
                val allKnownTracks = (likedSongs + downloadedSongs).distinctBy { it.videoId }
                val persona = summarizeLibrary(likedSongs, downloadedSongs)
                fallbackPersona = persona

                val recommendations = mutableListOf<Track>()
                val seedVideoId = allKnownTracks.firstOrNull()?.videoId

                if (seedVideoId != null) {
                    songRepository.getRelatedData(seedVideoId).collect { res ->
                        if (res is Resource.Success && !res.data?.first.isNullOrEmpty()) {
                            recommendations.addAll(res.data!!.first.take(15))
                        }
                    }
                }

                if (recommendations.isEmpty()) {
                    homeRepository.getNewRelease("New Releases", "Music Videos").collect { res ->
                        if (res is Resource.Success && !res.data.isNullOrEmpty()) {
                            val list = res.data!!.flatMap { it.contents }.filterNotNull().map { it.toTrack() }
                            recommendations.addAll(list.take(15))
                        }
                    }
                }

                _tasteState.value = TasteState.Ready(
                    persona = persona,
                    recommendations = recommendations.distinctBy { it.videoId }
                )
            } catch (e: Exception) {
                e.printStackTrace()
                fallbackPersona?.let {
                    _tasteState.value = TasteState.Ready(persona = it, recommendations = emptyList())
                }
            }
        }
    }

    companion object {
        internal fun summarizeLibrary(
            likedSongs: List<SongEntity>,
            downloadedSongs: List<SongEntity>
        ): TastePersona {
            val allKnownTracks = (likedSongs + downloadedSongs).distinctBy { it.videoId }

            val artistCounts = mutableMapOf<String, Int>()
            allKnownTracks.forEach { song ->
                song.artistName?.forEach { artist ->
                    if (artist.isNotBlank()) {
                        artistCounts[artist] = (artistCounts[artist] ?: 0) + 1
                    }
                }
            }

            val topArtists = artistCounts.entries
                .sortedByDescending { it.value }
                .take(5)
                .map { it.key to it.value }

            val varietyScore = if (allKnownTracks.isEmpty()) {
                0
            } else {
                ((artistCounts.size * 100) / allKnownTracks.size).coerceIn(10, 100)
            }

            val (personaTitle, personaSubtitle, personaDesc) = when {
                allKnownTracks.isEmpty() -> Triple(
                    "New Library",
                    "No saved or downloaded tracks yet",
                    "Like or download songs while listening to build your artist summary and recommendations."
                )
                artistCounts.size <= 2 -> Triple(
                    "Focused Listener",
                    "${artistCounts.size} ${if (artistCounts.size == 1) "artist" else "artists"} across ${allKnownTracks.size} ${if (allKnownTracks.size == 1) "track" else "tracks"}",
                    "Your library centers on a tight rotation of favorite artists."
                )
                varietyScore >= 70 -> Triple(
                    "Wide-Ranging Listener",
                    "${artistCounts.size} artists across ${allKnownTracks.size} tracks",
                    "Most tracks in your library come from different artists, keeping your rotation broad."
                )
                else -> Triple(
                    "Steady Collector",
                    "${artistCounts.size} artists across ${allKnownTracks.size} tracks",
                    "You balance repeat favorites with new discoveries across your saved catalog."
                )
            }

            return TastePersona(
                title = personaTitle,
                subtitle = personaSubtitle,
                description = personaDesc,
                libraryBreakdown = listOf(
                    "Liked" to likedSongs.size,
                    "Offline" to downloadedSongs.size,
                    "Artists" to artistCounts.size
                ),
                topArtists = topArtists,
                totalSongsAnalyzed = allKnownTracks.size,
                varietyScore = varietyScore
            )
        }
    }
}
