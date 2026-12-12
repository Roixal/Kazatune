package com.kazatune.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.songs.SongsResult
import com.maxrave.domain.data.player.GenericMediaItem
import com.maxrave.domain.extension.toGenericMediaItem
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.repository.SearchRepository
import com.maxrave.domain.repository.SongRepository
import com.maxrave.domain.utils.Resource
import com.maxrave.domain.utils.toTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import org.koin.mp.KoinPlatform
import java.util.ServiceLoader

private val background = Color(0xFF09090B)
private val panel = Color(0xFF151518)
private val accent = Color(0xFFFF3F70)

private enum class DesktopTab(val label: String) {
    HOME("Discover"),
    SEARCH("Search"),
    LIBRARY("Library"),
    SETTINGS("Settings"),
}

@Composable
fun DesktopApp() {
    val koin = remember { KoinPlatform.getKoin() }
    val playerHandler = remember { koin.get<MediaPlayerHandler>() }
    val searchRepository = remember { koin.get<SearchRepository>() }
    val songRepository = remember { koin.get<SongRepository>() }
    val nowPlaying by playerHandler.nowPlaying.collectAsState()
    val controlState by playerHandler.controlState.collectAsState()
    var activeTab by remember { mutableStateOf(DesktopTab.HOME) }
    var browserOpen by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<SongsResult>>(emptyList()) }
    var likedSongs by remember { mutableStateOf<List<SongEntity>>(emptyList()) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var searchError by remember { mutableStateOf<String?>(null) }
    var gestureError by remember { mutableStateOf<String?>(null) }

    val gestureEngine = remember {
        ServiceLoader.load(HandGestureEngine::class.java).iterator().asSequence().firstOrNull()
    }
    var gestureEnabled by remember { mutableStateOf(false) }
    val cameraFrame = if (gestureEngine == null) null else gestureEngine.previewFrame.collectAsState().value
    val handPointer = if (gestureEngine == null) null else gestureEngine.pointer.collectAsState().value
    val engineRunning = if (gestureEngine == null) false else gestureEngine.isRunning.collectAsState().value
    val engineError = if (gestureEngine == null) null else gestureEngine.error.collectAsState().value
    val gestureRouter = remember { GestureActionRouter() }

    LaunchedEffect(songRepository) {
        songRepository.getLikedSongs().collect { likedSongs = it }
    }

    DisposableEffect(playerHandler) {
        onDispose { playerHandler.release() }
    }

    LaunchedEffect(query) {
        searchResults = emptyList()
        searchError = null
        if (query.trim().length < 2) return@LaunchedEffect

        delay(300)
        try {
            searchRepository.getSearchDataSong(query.trim()).collect { resource ->
                when (resource) {
                    is Resource.Success -> {
                        searchResults = resource.data.orEmpty()
                        searchError = null
                    }
                    is Resource.Error -> {
                        searchResults = resource.data.orEmpty()
                        searchError = resource.message ?: "Search failed"
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            searchResults = emptyList()
            searchError = e.message ?: "Search failed"
        }
    }

    LaunchedEffect(gestureEngine, gestureEnabled) {
        val engine = gestureEngine ?: return@LaunchedEffect
        if (!gestureEnabled) {
            engine.stop()
            return@LaunchedEffect
        }
        gestureError = null
        try {
            engine.start()
            engine.events.collect { event ->
                when (gestureRouter.route(event)) {
                    GestureAction.OPEN_BROWSER -> browserOpen = true
                    GestureAction.CLOSE_BROWSER -> browserOpen = false
                    GestureAction.NEXT_TILE -> if (browserOpen && searchResults.isNotEmpty()) {
                        selectedIndex = (selectedIndex + 1).mod(searchResults.size)
                    }
                    GestureAction.PREVIOUS_TILE -> if (browserOpen && searchResults.isNotEmpty()) {
                        selectedIndex = (selectedIndex - 1).mod(searchResults.size)
                    }
                    GestureAction.SELECT_TILE -> if (browserOpen) {
                        searchResults.getOrNull(selectedIndex)?.let { playSong(playerHandler, it) }
                    }
                    null -> Unit
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            gestureError = e.message ?: "Gesture engine failed"
        } finally {
            engine.stop()
        }
    }

    val effectiveGestureError = gestureError ?: engineError

    MaterialTheme(colorScheme = darkColorScheme(background = background, surface = panel, primary = accent)) {
        Box(Modifier.fillMaxSize().background(background)) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.weight(1f)) {
                    Sidebar(
                        activeTab = activeTab,
                        onTabSelected = { activeTab = it },
                        gestureAvailable = gestureEngine != null,
                        gestureEnabled = gestureEnabled,
                        gestureRunning = engineRunning,
                        onToggleGesture = { gestureEnabled = !gestureEnabled },
                        onOpenGestureBrowser = { browserOpen = true },
                    )

                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 34.dp, vertical = 28.dp),
                    ) {
                        when (activeTab) {
                            DesktopTab.HOME -> HomeScreen(onOpenGestureBrowser = { browserOpen = true })
                            DesktopTab.SEARCH -> SearchContent(
                                query = query,
                                onQueryChange = { query = it },
                                results = searchResults,
                                error = searchError,
                                onPlay = { playSong(playerHandler, it) },
                            )
                            DesktopTab.LIBRARY -> LibraryContent(
                                songs = likedSongs,
                                onPlay = { playTrack(playerHandler, it.toTrack()) },
                            )
                            DesktopTab.SETTINGS -> SettingsContent(
                                gestureReady = gestureEngine != null,
                                gestureEnabled = gestureEnabled,
                                gestureRunning = engineRunning,
                                onToggleGesture = { gestureEnabled = !gestureEnabled },
                                gestureError = effectiveGestureError,
                            )
                        }
                    }
                }

                PlayerBar(
                    item = nowPlaying,
                    isPlaying = controlState.isPlaying,
                    playerHandler = playerHandler,
                )
            }

            if (browserOpen) {
                AmbientGestureBrowser(
                    songs = searchResults,
                    selectedIndex = selectedIndex,
                    onSelectedIndexChange = { selectedIndex = it },
                    gestureReady = gestureEngine != null,
                    gestureEnabled = gestureEnabled,
                    gestureRunning = engineRunning,
                    gestureError = effectiveGestureError,
                    onToggleGesture = { gestureEnabled = !gestureEnabled },
                    cameraFrame = cameraFrame,
                    handPointer = handPointer,
                    onClose = { browserOpen = false },
                    onPlay = { song -> playSong(playerHandler, song) },
                )
            }
        }
    }
}

@Composable
private fun Sidebar(
    activeTab: DesktopTab,
    onTabSelected: (DesktopTab) -> Unit,
    gestureAvailable: Boolean,
    gestureEnabled: Boolean,
    gestureRunning: Boolean,
    onToggleGesture: () -> Unit,
    onOpenGestureBrowser: () -> Unit,
) {
    Column(
        modifier = Modifier.width(230.dp).fillMaxHeight().background(Color(0xFF101013)).padding(22.dp),
    ) {
        Text("SKIM", color = Color.White, fontWeight = FontWeight.Black, fontSize = 23.sp)
        Text("MUSIC", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(38.dp))
        DesktopTab.entries.forEach { tab ->
            val selected = activeTab == tab
            Text(
                text = tab.label,
                color = if (selected) Color.White else Color(0xFF92929A),
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (selected) Color(0xFF25252B) else Color.Transparent)
                    .clickable { onTabSelected(tab) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            )
            Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.weight(1f))
        Text("HAND MODE", color = Color(0xFF85858D), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))
        Button(onClick = onOpenGestureBrowser, modifier = Modifier.fillMaxWidth()) {
            Text("Open ambient view")
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onToggleGesture,
            enabled = gestureAvailable,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (gestureEnabled) "Stop camera" else "Enable camera")
        }
        Spacer(Modifier.height(10.dp))
        Text(
            when {
                !gestureAvailable -> "Gesture engine not connected"
                gestureRunning -> "Camera tracking active"
                gestureEnabled -> "Starting gesture camera..."
                else -> "Camera paused (opt-in)"
            },
            color = Color(0xFF777780),
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun HomeScreen(onOpenGestureBrowser: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Text("Music, in your space.", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Text("Discover tracks and control your listening with natural movement.", color = Color(0xFFAAAAB2), fontSize = 16.sp)
        Surface(
            color = panel,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().height(270.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    Text("AMBIENT MUSIC BROWSER", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("Reach out. Find a song. Keep listening.", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
                    Text("A special hand sign will open a camera-backed canvas of floating album art.", color = Color(0xFFAAAAB2))
                    Button(onClick = onOpenGestureBrowser) { Text("Preview the experience") }
                }
                Box(
                    modifier = Modifier.size(190.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF6D2142), Color(0xFF25234B), Color(0xFF101013)))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✦", fontSize = 66.sp, color = Color.White)
                }
            }
        }
        Text("Search the catalog to populate the ambient browser with tracks.", color = Color(0xFF777780), fontSize = 13.sp)
    }
}

@Composable
private fun SearchContent(
    query: String,
    onQueryChange: (String) -> Unit,
    results: List<SongsResult>,
    error: String?,
    onPlay: (SongsResult) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Text("Search", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Songs, artists, albums") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(0.7f),
        )
        Spacer(Modifier.height(18.dp))
        error?.let { Text(it, color = Color(0xFFFF8B9F)) }
        if (query.length < 2) {
            Text("Type at least two characters to search.", color = Color(0xFF92929A))
        } else if (results.isEmpty() && error == null) {
            Text("Searching…", color = Color(0xFF92929A))
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(results, key = { _, item -> item.videoId }) { _, song ->
                SongRow(song = song, onClick = { onPlay(song) })
            }
        }
    }
}

@Composable
private fun SongRow(song: SongsResult, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(panel).clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Artwork(song, Modifier.size(56.dp))
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(song.title ?: "Unknown track", color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(song.artists.orEmpty().joinToString { it.name }, color = Color(0xFF9B9BA3), fontSize = 13.sp)
        }
        Text(song.duration.orEmpty(), color = Color(0xFF777780), fontSize = 12.sp)
    }
}

@Composable
private fun LibraryContent(
    songs: List<SongEntity>,
    onPlay: (SongEntity) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Text("Your library", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("${songs.size} liked tracks", color = Color(0xFFAAAAB2), modifier = Modifier.padding(top = 8.dp, bottom = 16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(songs, key = { _, song -> song.videoId }) { _, song ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(panel).clickable { onPlay(song) }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Artwork(song.thumbnails, song.title, Modifier.size(56.dp))
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(song.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(song.artistName.orEmpty().joinToString(), color = Color(0xFF9B9BA3), fontSize = 13.sp)
                    }
                    Text(song.duration.orEmpty(), color = Color(0xFF777780), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsContent(
    gestureReady: Boolean,
    gestureEnabled: Boolean,
    gestureRunning: Boolean,
    onToggleGesture: () -> Unit,
    gestureError: String?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Playback and account settings are powered by the shared app backend.", color = Color(0xFFAAAAB2))
        Text(
            when {
                !gestureReady -> "Hand gesture recognition awaits a selected provider."
                gestureRunning -> "Hand gesture recognition is active."
                gestureEnabled -> "Starting Python hand-gesture camera worker..."
                else -> "Hand gesture provider is registered (camera disabled until enabled)."
            },
            color = if (gestureRunning) Color(0xFF7ED9A4) else Color(0xFFFFC782),
        )
        if (gestureReady) {
            Button(onClick = onToggleGesture) {
                Text(if (gestureEnabled) "Disable camera gestures" else "Enable camera gestures")
            }
        }
        Text(
            "Gestures: Peace/V sign opens browser, Swipe moves selection, Open palm plays track, Fist closes.",
            color = Color(0xFF92929A),
            fontSize = 13.sp,
        )
        gestureError?.let { Text("Gesture engine error: $it", color = Color(0xFFFF8B9F)) }
    }
}

@Composable
private fun PlayerBar(
    item: GenericMediaItem?,
    isPlaying: Boolean,
    playerHandler: MediaPlayerHandler,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(86.dp).background(Color(0xFF111114)).padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (item?.metadata?.artworkUri != null) {
            Artwork(item.metadata.artworkUri, item.metadata.title.orEmpty(), Modifier.size(48.dp))
        } else {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(panel))
        }
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(item?.metadata?.title ?: "Nothing playing", color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(item?.metadata?.artist.orEmpty(), color = Color(0xFF92929A), fontSize = 12.sp)
        }
        Button(onClick = { playerHandler.player.seekToPrevious() }) { Text("Previous") }
        Spacer(Modifier.width(8.dp))
        Button(onClick = { if (isPlaying) playerHandler.player.pause() else playerHandler.player.play() }) {
            Text(if (isPlaying) "Pause" else "Play")
        }
        Spacer(Modifier.width(8.dp))
        Button(onClick = { playerHandler.player.seekToNext() }) { Text("Next") }
    }
}

@Composable
private fun AmbientGestureBrowser(
    songs: List<SongsResult>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    gestureReady: Boolean,
    gestureEnabled: Boolean,
    gestureRunning: Boolean,
    gestureError: String?,
    onToggleGesture: () -> Unit,
    cameraFrame: ImageBitmap?,
    handPointer: HandPointer?,
    onClose: () -> Unit,
    onPlay: (SongsResult) -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(Color(0xFF08080B)),
    ) {
        val cameraLabel = when {
            !gestureReady -> "CAMERA PROVIDER NOT CONNECTED"
            gestureRunning -> "LIVE CAMERA PREVIEW"
            gestureEnabled -> "STARTING CAMERA..."
            else -> "CAMERA PAUSED (OPT-IN)"
        }
        Box(
            Modifier.fillMaxSize()
                .background(Brush.radialGradient(listOf(Color(0xFF343139), Color(0xFF17171C), Color(0xFF08080B))))
        )
        cameraFrame?.let { frame ->
            androidx.compose.foundation.Image(
                bitmap = frame,
                contentDescription = "Live camera preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.6f,
            )
        }
        Column(Modifier.align(Alignment.TopStart).padding(28.dp)) {
            Text("AMBIENT BROWSER", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Text(cameraLabel, color = if (gestureRunning) Color(0xFF8FE2B0) else Color(0xFFFFC782), fontSize = 11.sp)
            gestureError?.let {
                Text(it, color = Color(0xFFFF8B9F), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(22.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (gestureReady) {
                Button(onClick = onToggleGesture) {
                    Text(if (gestureEnabled) "Stop camera" else "Enable camera")
                }
            }
            Button(onClick = onClose) { Text("Close") }
        }

        Box(
            modifier = Modifier.align(Alignment.Center).size(260.dp).clip(CircleShape)
                .border(1.dp, Color(0x55FFFFFF), CircleShape)
                .background(Brush.radialGradient(listOf(Color(0x664A3648), Color(0x3320212A), Color.Transparent))),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (gestureRunning) "Show your hand" else "Camera view", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        gestureRunning -> "V = open • Swipe = browse • Palm = play • Fist = close"
                        gestureReady -> "Enable camera to control with hand signs"
                        else -> "Connect a gesture engine to activate"
                    },
                    color = Color(0xFFB5B5BD),
                    fontSize = 12.sp,
                )
            }
        }

        handPointer?.let { pointer ->
            val pointerSize = 24.dp
            val maxX = (maxWidth - pointerSize).coerceAtLeast(0.dp)
            val maxY = (maxHeight - pointerSize).coerceAtLeast(0.dp)
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (maxX * pointer.x.coerceIn(0f, 1f)).roundToPx(),
                            y = (maxY * pointer.y.coerceIn(0f, 1f)).roundToPx(),
                        )
                    }
                    .size(pointerSize)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.85f))
                    .border(2.dp, Color.White, CircleShape),
            )
        }

        val tilePositions = listOf(
            0.06f to 0.19f, 0.24f to 0.10f, 0.47f to 0.12f, 0.73f to 0.18f,
            0.02f to 0.46f, 0.78f to 0.44f, 0.12f to 0.72f, 0.37f to 0.80f,
            0.67f to 0.73f, 0.86f to 0.68f,
        )
        songs.take(tilePositions.size).forEachIndexed { index, song ->
            val position = tilePositions[index]
            val tileSize = 96.dp
            val maxX = (maxWidth - tileSize).coerceAtLeast(0.dp)
            val maxY = (maxHeight - tileSize).coerceAtLeast(0.dp)
            Box(
                modifier = Modifier.offset {
                    IntOffset(
                        x = (maxX * position.first).roundToPx(),
                        y = (maxY * position.second).roundToPx(),
                    )
                },
            ) {
                AmbientTile(
                    song = song,
                    selected = index == selectedIndex,
                    onClick = {
                        onSelectedIndexChange(index)
                        onPlay(song)
                    },
                )
            }
        }
        if (songs.isEmpty()) {
            Text(
                "Search for music to see artwork float around you.",
                color = Color(0xFFB5B5BD),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 34.dp),
            )
        }
    }
}

@Composable
private fun AmbientTile(song: SongsResult, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(96.dp).clickable(onClick = onClick).padding(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(84.dp).clip(RoundedCornerShape(12.dp))
                .border(if (selected) 2.dp else 1.dp, if (selected) accent else Color(0x88FFFFFF), RoundedCornerShape(12.dp)),
        ) {
            Artwork(song, Modifier.fillMaxSize())
        }
        Text(
            song.title ?: "Unknown track",
            color = Color.White,
            fontSize = 10.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun Artwork(song: SongsResult, modifier: Modifier = Modifier) {
    val url = song.thumbnails?.maxByOrNull { it.width }?.url
    Artwork(url, song.title.orEmpty(), modifier)
}

@Composable
private fun Artwork(url: String?, description: String, modifier: Modifier = Modifier) {
    if (url.isNullOrBlank()) {
        Box(
            modifier.clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF552C50), Color(0xFF253E59)))),
            contentAlignment = Alignment.Center,
        ) {
            Text(description.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }
    } else {
        AsyncImage(
            model = url,
            contentDescription = description,
            modifier = modifier.clip(RoundedCornerShape(10.dp)),
        )
    }
}

private fun playSong(playerHandler: MediaPlayerHandler, result: SongsResult) {
    playTrack(playerHandler, result.toTrack())
}

private fun playTrack(playerHandler: MediaPlayerHandler, track: Track) {
    playerHandler.clearMediaItems()
    playerHandler.addMediaItem(track.toGenericMediaItem(), playWhenReady = true)
}

private fun SongsResult.toTrack(): Track =
    Track(
        album = album,
        artists = artists,
        duration = duration,
        durationSeconds = durationSeconds,
        isAvailable = true,
        isExplicit = isExplicit ?: false,
        likeStatus = null,
        thumbnails = thumbnails,
        title = title ?: "Unknown",
        videoId = videoId,
        videoType = videoType,
        category = category,
        feedbackTokens = feedbackTokens,
        resultType = resultType,
    )
