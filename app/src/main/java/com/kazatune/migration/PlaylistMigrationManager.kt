package com.kazatune.migration

import android.content.Context
import com.kazatune.mix.PlaylistMixManager
import com.kazatune.viewmodel.toTrack
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.PairSongLocalPlaylist
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.extension.now
import com.maxrave.domain.repository.ImportRepository
import com.maxrave.domain.repository.LocalPlaylistRepository
import com.maxrave.domain.repository.PlaylistRepository
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.LocalResource
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.toSongEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed interface MigrationState {
    data object Idle : MigrationState
    data class Processing(
        val playlistName: String,
        val progress: String,
        val current: Int,
        val total: Int
    ) : MigrationState
    data class Success(val playlistTitle: String, val songCount: Int) : MigrationState
    data class Error(val message: String) : MigrationState
    data object Cancelled : MigrationState
}

/**
 * Process-scoped background playlist migration coordinator so imports continue
 * when the dialog closes and report live progress + cancellation to [PlaylistMigrationService].
 */
class PlaylistMigrationManager(
    private val context: Context?,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val playlistRepository: PlaylistRepository,
    private val searchRepository: SearchRepository,
    private val songRepository: SongRepository,
    private val importRepository: ImportRepository,
    private val playlistMixManager: PlaylistMixManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var migrationJob: Job? = null

    private val _migrationState = MutableStateFlow<MigrationState>(MigrationState.Idle)
    val migrationState: StateFlow<MigrationState> = _migrationState.asStateFlow()

    fun resetState() {
        if (_migrationState.value !is MigrationState.Processing) {
            _migrationState.value = MigrationState.Idle
        }
    }

    fun cancelMigration() {
        migrationJob?.cancel()
        migrationJob = null
        _migrationState.value = MigrationState.Cancelled
    }

    fun startMigration(name: String, rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) {
            _migrationState.value = MigrationState.Error("Please enter a playlist URL, tracklist, or JSON data")
            return
        }

        val displayTitle = name.trim().ifBlank { "Playlist Import" }
        migrationJob?.cancel()
        _migrationState.value = MigrationState.Processing(displayTitle, "Analyzing import data...", 0, 0)
        context?.let { PlaylistMigrationService.start(it) }

        migrationJob = scope.launch {
            runMigrationInternal(name.trim(), displayTitle, trimmed)
        }
    }

    internal suspend fun runMigrationForTest(name: String, rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) {
            _migrationState.value = MigrationState.Error("Please enter a playlist URL, tracklist, or JSON data")
            return
        }
        val displayTitle = name.trim().ifBlank { "Playlist Import" }
        _migrationState.value = MigrationState.Processing(displayTitle, "Analyzing import data...", 0, 0)
        runMigrationInternal(name.trim(), displayTitle, trimmed)
    }

    private suspend fun runMigrationInternal(name: String, displayTitle: String, trimmed: String) {
        try {
            when {
                trimmed.startsWith("{") && trimmed.endsWith("}") -> {
                    val mixedPayload = playlistMixManager.parseImportedMixedPlaylist(trimmed, "temp")
                    if (mixedPayload != null && mixedPayload.trackQueries.isNotEmpty()) {
                        val finalTitle = name.ifBlank { mixedPayload.title }
                        val resolvedTracks = resolveQueriesToTracks(finalTitle, mixedPayload.trackQueries.map { it.second })
                        if (resolvedTracks.isEmpty()) {
                            _migrationState.value = MigrationState.Error("Could not match tracks from shared Mixed Playlist.")
                            return
                        }
                        saveMigratedPlaylist(title = finalTitle, tracks = resolvedTracks)
                        val savedPlaylist = localPlaylistRepository.getAllLocalPlaylists().firstOrNull()
                            ?.filter { it.title == finalTitle }
                            ?.maxByOrNull { it.id }
                        if (savedPlaylist != null) {
                            val remappedId = "local_${savedPlaylist.id}"
                            playlistMixManager.saveSettings(
                                mixedPayload.settings.copy(playlistId = remappedId, mixEnabled = true)
                            )
                        }
                    } else {
                        importRepository.import(trimmed, "Invalid backup file format").collect {
                            _migrationState.value = MigrationState.Processing(displayTitle, "Importing backup...", 1, 1)
                        }
                        _migrationState.value = MigrationState.Success(name.ifBlank { "Restored Playlist" }, 1)
                    }
                }

                trimmed.contains("youtube.com") || trimmed.contains("youtu.be") -> {
                    val playlistId = extractYouTubePlaylistId(trimmed)
                    if (playlistId.isNullOrBlank()) {
                        _migrationState.value = MigrationState.Error("Could not parse YouTube playlist ID from URL")
                        return
                    }

                    _migrationState.value = MigrationState.Processing(displayTitle, "Fetching playlist from YouTube Music...", 0, 1)
                    playlistRepository.getFullPlaylistData(playlistId, "views").collect { res ->
                        currentCoroutineContext().ensureActive()
                        if (res is Resource.Success && res.data != null) {
                            val playlistData = res.data!!
                            val tracks = playlistData.tracks
                            if (tracks.isEmpty()) {
                                _migrationState.value = MigrationState.Error("Playlist contains no playable tracks")
                                return@collect
                            }
                            saveMigratedPlaylist(
                                title = name.ifBlank { playlistData.title ?: "Imported Playlist" },
                                tracks = tracks
                            )
                        } else if (res is Resource.Error) {
                            _migrationState.value = MigrationState.Error(res.message ?: "Failed to fetch playlist")
                        }
                    }
                }

                trimmed.contains("spotify.com") || trimmed.contains("spotify.link") || trimmed.contains("spoti.fi") -> {
                    _migrationState.value = MigrationState.Processing(displayTitle, "Fetching Spotify playlist...", 0, 1)
                    val spotifyResult = fetchSpotifyPlaylistTracks(trimmed)
                    currentCoroutineContext().ensureActive()
                    if (spotifyResult == null || spotifyResult.second.isEmpty()) {
                        _migrationState.value = MigrationState.Error(
                            "Could not read this Spotify link. Make sure the playlist is public, or paste the tracklist (Song - Artist per line)."
                        )
                        return
                    }

                    val (spotifyTitle, spotifyQueries) = spotifyResult
                    val resolvedTitle = name.ifBlank { spotifyTitle.ifBlank { "Spotify Import" } }
                    val resolvedTracks = resolveTrackQueries(resolvedTitle, spotifyQueries)
                    if (resolvedTracks.isEmpty()) {
                        _migrationState.value = MigrationState.Error("Could not match any Spotify tracks on YouTube Music.")
                        return
                    }
                    saveMigratedPlaylist(title = resolvedTitle, tracks = resolvedTracks)
                }

                else -> {
                    val lines = trimmed.lines()
                        .map { it.trim().removePrefix("-").removePrefix("•").trim() }
                        .filter { it.isNotBlank() && !it.startsWith("http") }

                    if (lines.isEmpty()) {
                        _migrationState.value = MigrationState.Error("No valid song names found to convert.")
                        return
                    }

                    val finalTitle = name.ifBlank { "Migrated Playlist" }
                    val resolvedTracks = resolveQueriesToTracks(finalTitle, lines)
                    if (resolvedTracks.isEmpty()) {
                        _migrationState.value = MigrationState.Error("Could not match any tracks on YouTube Music.")
                        return
                    }
                    saveMigratedPlaylist(title = finalTitle, tracks = resolvedTracks)
                }
            }
        } catch (e: CancellationException) {
            _migrationState.value = MigrationState.Cancelled
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            _migrationState.value = MigrationState.Error("Migration error: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    internal data class TrackQuery(
        val title: String,
        val artist: String = "",
        val durationSec: Int? = null
    )

    private suspend fun resolveQueriesToTracks(playlistName: String, queries: List<String>): List<Track> {
        val structured = queries.map { raw ->
            val parts = raw.split(" - ", " – ", limit = 2)
            if (parts.size == 2) TrackQuery(parts[0].trim(), parts[1].trim())
            else TrackQuery(raw.trim())
        }
        return resolveTrackQueries(playlistName, structured)
    }

    private suspend fun resolveTrackQueries(playlistName: String, queries: List<TrackQuery>): List<Track> {
        val resolvedTracks = mutableListOf<Track>()
        val total = queries.size

        for (index in queries.indices) {
            currentCoroutineContext().ensureActive()
            val query = queries[index]
            _migrationState.value = MigrationState.Processing(
                playlistName = playlistName,
                progress = "Matching \"${query.title}\"...",
                current = index + 1,
                total = total
            )

            try {
                val primaryArtist = query.artist.split(",").firstOrNull()?.trim().orEmpty()
                val primarySearch = if (primaryArtist.isNotBlank()) "${query.title} $primaryArtist" else query.title
                var bestMatch = searchAndScoreBestTrack(primarySearch, query)

                if (bestMatch == null) {
                    val cleanedTitle = cleanTrackTitleForSearch(query.title)
                    val fallbackSearch = if (primaryArtist.isNotBlank()) "$cleanedTitle $primaryArtist" else cleanedTitle
                    if (fallbackSearch != primarySearch && fallbackSearch.isNotBlank()) {
                        bestMatch = searchAndScoreBestTrack(fallbackSearch, query.copy(title = cleanedTitle))
                    }
                }

                if (bestMatch != null) {
                    resolvedTracks.add(bestMatch)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return resolvedTracks
    }

    private suspend fun searchAndScoreBestTrack(searchText: String, target: TrackQuery): Track? {
        val searchRes = searchRepository.getSearchDataSong(searchText)
            .firstOrNull { it is Resource.Success || it is Resource.Error }
        val candidates = searchRes?.data.orEmpty()
        if (candidates.isEmpty()) return null

        val scored = candidates.map { candidate ->
            candidate to scoreCandidate(candidate, target)
        }.maxByOrNull { it.second } ?: return null

        val minThreshold = if (target.artist.isNotBlank()) 35 else 25
        return if (scored.second >= minThreshold) scored.first.toTrack() else null
    }

    private fun cleanTrackTitleForSearch(title: String): String =
        title
            .replace(Regex("""(?i)\s*[\(\[](feat\.?|ft\.?|with|remaster(?:ed)?|explicit|album\s*version)[^\)\]]*[\)\]]"""), "")
            .replace(Regex("""(?i)\s*-\s*(remaster(?:ed)?|single\s*version|radio\s*edit).*$"""), "")
            .trim()

    private fun fetchSpotifyPlaylistTracks(rawUrl: String): Pair<String, List<TrackQuery>>? {
        return try {
            var resolvedUrl = extractTrustedSpotifyUrl(rawUrl) ?: return null
            val host = java.net.URI(resolvedUrl).host?.lowercase()
            if (host == "spotify.link" || host == "spoti.fi") {
                val conn = (URL(resolvedUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("User-Agent", "Mozilla/5.0")
                }
                try {
                    conn.inputStream.use {}
                    resolvedUrl = extractTrustedSpotifyUrl(conn.url.toString()) ?: return null
                } finally {
                    conn.disconnect()
                }
            }

            val match = Regex("""open\.spotify\.com/(?:intl-[a-z-]+/)?(playlist|album)/([a-zA-Z0-9]+)""")
                .find(resolvedUrl) ?: return null
            val entityType = match.groupValues[1]
            val entityId = match.groupValues[2]

            val embedUrl = "https://open.spotify.com/embed/$entityType/$entityId"
            val conn = (URL(embedUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12_000
                readTimeout = 12_000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            }
            val html = try {
                conn.inputStream.use { readBoundedUtf8(it, MAX_SPOTIFY_HTML_BYTES) }
            } finally {
                conn.disconnect()
            }
            val nextDataMatch = Regex("""<script id="__NEXT_DATA__" type="application/json">(.*?)</script>""")
                .find(html) ?: return null

            val root = JSONObject(nextDataMatch.groupValues[1])
            val entity = root
                .getJSONObject("props")
                .getJSONObject("pageProps")
                .getJSONObject("state")
                .getJSONObject("data")
                .getJSONObject("entity")

            val title = entity.optString("name", "").ifBlank { entity.optString("title", "Spotify Playlist") }
            val trackList = entity.optJSONArray("trackList") ?: return null
            val queries = mutableListOf<TrackQuery>()
            for (i in 0 until trackList.length()) {
                val item = trackList.getJSONObject(i)
                val trackTitle = item.optString("title", "").replace('\u00A0', ' ').trim()
                val subtitle = item.optString("subtitle", "").replace('\u00A0', ' ').trim()
                val durationMs = item.optInt("duration", 0)
                val durationSec = if (durationMs > 0) durationMs / 1000 else null
                if (trackTitle.isNotBlank()) {
                    queries.add(TrackQuery(title = trackTitle, artist = subtitle, durationSec = durationSec))
                }
            }
            Pair(title, queries)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private suspend fun saveMigratedPlaylist(title: String, tracks: List<Track>) {
        currentCoroutineContext().ensureActive()
        val videoIds = tracks.map { it.videoId }
        tracks.forEach { track ->
            currentCoroutineContext().ensureActive()
            try {
                songRepository.insertSong(track.toSongEntity()).collect {}
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {}
        }

        val playlistEntity = LocalPlaylistEntity(
            title = title,
            tracks = videoIds,
            thumbnail = tracks.firstOrNull()?.thumbnails?.lastOrNull()?.url
        )

        localPlaylistRepository.insertLocalPlaylist(playlistEntity, "Success").collect { res ->
            currentCoroutineContext().ensureActive()
            when (res) {
                is LocalResource.Success -> {
                    val saved = localPlaylistRepository.getAllLocalPlaylists().firstOrNull()
                        ?.filter { it.title == title }
                        ?.maxByOrNull { it.id }
                    if (saved != null) {
                        tracks.forEachIndexed { index, track ->
                            runCatching {
                                localPlaylistRepository.insertPairSongLocalPlaylist(
                                    PairSongLocalPlaylist(
                                        playlistId = saved.id,
                                        songId = track.videoId,
                                        position = index,
                                        inPlaylist = now()
                                    )
                                )
                            }
                        }
                    }
                    _migrationState.value = MigrationState.Success(
                        playlistTitle = title,
                        songCount = tracks.size
                    )
                }
                is LocalResource.Error -> {
                    _migrationState.value = MigrationState.Error(res.message ?: "Failed to save playlist")
                }
                else -> {}
            }
        }
    }

    private fun extractYouTubePlaylistId(url: String): String? =
        Regex("""[?&]list=([^&#]+)""").find(url)?.groupValues?.getOrNull(1)

    internal companion object {
        private val ALLOWED_SPOTIFY_HOSTS = setOf("open.spotify.com", "spotify.link", "spoti.fi")
        private const val MAX_SPOTIFY_HTML_BYTES = 2 * 1024 * 1024

        internal fun extractTrustedSpotifyUrl(rawInput: String): String? {
            val candidate = rawInput.lines()
                .map { it.trim() }
                .firstOrNull { it.startsWith("https://", ignoreCase = true) }
                ?: return null
            return try {
                val uri = java.net.URI(candidate)
                if (!uri.scheme.equals("https", ignoreCase = true)) return null
                if (!uri.userInfo.isNullOrEmpty()) return null
                val host = uri.host?.lowercase() ?: return null
                if (host !in ALLOWED_SPOTIFY_HOSTS) return null
                uri.toString()
            } catch (_: Exception) {
                null
            }
        }

        private fun readBoundedUtf8(input: java.io.InputStream, maxBytes: Int): String {
            val buffer = ByteArray(8192)
            val out = java.io.ByteArrayOutputStream()
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                total += read
                if (total > maxBytes) {
                    throw IllegalStateException("Response exceeded $maxBytes bytes")
                }
                out.write(buffer, 0, read)
            }
            return out.toString(Charsets.UTF_8.name())
        }

        internal fun scoreCandidate(candidate: SongsResult, target: TrackQuery): Int {
            val candTitle = normalizeText(candidate.title.orEmpty())
            val targetTitle = normalizeText(target.title)
            if (candTitle.isBlank() || targetTitle.isBlank()) return -100

            var score = 0
            when {
                candTitle == targetTitle -> score += 60
                candTitle.contains(targetTitle) || targetTitle.contains(candTitle) -> score += 38
                else -> {
                    val targetTokens = targetTitle.split(" ").filter { it.length > 1 }.toSet()
                    val candTokens = candTitle.split(" ").filter { it.length > 1 }.toSet()
                    if (targetTokens.isNotEmpty()) {
                        val overlap = targetTokens.intersect(candTokens).size.toFloat() / targetTokens.size
                        score += (overlap * 35).toInt()
                    }
                }
            }

            if (target.artist.isNotBlank()) {
                val targetArtists = target.artist.split(",").map { normalizeText(it) }.filter { it.isNotBlank() }
                val candArtists = candidate.artists?.mapNotNull { normalizeText(it.name.orEmpty()).takeIf { n -> n.isNotBlank() } }.orEmpty()
                val artistMatched = targetArtists.any { ta ->
                    candArtists.any { ca -> ca == ta || ca.contains(ta) || ta.contains(ca) }
                }
                if (artistMatched) score += 35 else score -= 15
            }

            val targetDur = target.durationSec
            val candDur = candidate.durationSeconds
            if (targetDur != null && targetDur > 0 && candDur != null && candDur > 0) {
                val diff = kotlin.math.abs(targetDur - candDur)
                when {
                    diff <= 5 -> score += 20
                    diff <= 12 -> score += 10
                    diff > 45 -> score -= 25
                }
            }

            val unwantedTags = listOf("karaoke", "instrumental", "8d audio", "slowed", "reverb", "nightcore", "sped up")
            for (tag in unwantedTags) {
                if (candTitle.contains(tag) && !targetTitle.contains(tag)) {
                    score -= 40
                }
            }
            return score
        }

        private fun normalizeText(input: String): String =
            input.lowercase()
                .replace(Regex("""[^\p{L}\p{N}\s]"""), " ")
                .replace(Regex("""\s+"""), " ")
                .trim()
    }
}
