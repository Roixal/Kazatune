package com.kazatune.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.kazatune.ui.component.CreatePlaylistDialog
import com.kazatune.ui.component.SkimWaveLoader
import com.kazatune.ui.taste.TasteBottomSheet
import com.kazatune.viewmodel.OpenedPlaylistState
import com.kazatune.ui.theme.LiquidGlassCard
import com.kazatune.ui.theme.LiquidGlassColors
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.kazatune.ui.theme.AppBackground
import com.kazatune.ui.theme.AppCardBackground
import com.kazatune.ui.theme.AppCardBorder
import com.kazatune.ui.theme.DinProFamily
import com.kazatune.ui.theme.RessoAccent
import com.kazatune.ui.theme.RessoOnAccent
import com.kazatune.viewmodel.LibraryTab
import com.kazatune.viewmodel.LibraryViewModel
import com.maxrave.domain.data.entities.LocalPlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.utils.toTrack
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    libraryViewModel: LibraryViewModel = koinViewModel(),
    onPlayTrack: (Track) -> Unit = { /* default */ },
    onPlayTracks: (List<Track>, Int) -> Unit = { list, idx -> if (list.isNotEmpty()) onPlayTrack(list[idx]) },
    modifier: Modifier = Modifier
) {
    val selectedTab by libraryViewModel.selectedTab.collectAsStateWithLifecycle()
    val likedSongs by libraryViewModel.likedSongs.collectAsStateWithLifecycle()
    val downloadedSongs by libraryViewModel.downloadedSongs.collectAsStateWithLifecycle()
    val localPlaylists by libraryViewModel.localPlaylists.collectAsStateWithLifecycle()
    val ytPlaylists by libraryViewModel.ytPlaylists.collectAsStateWithLifecycle()
    val isLikedSongsBannerOpen by libraryViewModel.isLikedSongsBannerOpen.collectAsStateWithLifecycle()
    val isDownloadedSongsBannerOpen by libraryViewModel.isDownloadedSongsBannerOpen.collectAsStateWithLifecycle()
    val openedPlaylist by libraryViewModel.openedPlaylist.collectAsStateWithLifecycle()
    val mixConfigs by libraryViewModel.mixConfigs.collectAsStateWithLifecycle()
    val trackAudioMeta by libraryViewModel.trackAudioMeta.collectAsStateWithLifecycle()

    var showTasteSheet by remember { mutableStateOf(false) }
    var showMigrationDialog by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var playlistToDelete by remember { mutableStateOf<LocalPlaylistEntity?>(null) }
    var showClearDownloadsConfirm by remember { mutableStateOf(false) }
    var loadingYtPlaylistId by remember { mutableStateOf<String?>(null) }
    var activeMixTarget by remember { mutableStateOf<Triple<String, String, List<Track>>?>(null) }
    var isYtPlaylistsExpanded by remember { mutableStateOf(false) }
    val tasteSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Handle back button when any expanded view is open
    BackHandler(enabled = isLikedSongsBannerOpen || isDownloadedSongsBannerOpen || openedPlaylist != null) {
        when {
            openedPlaylist != null -> libraryViewModel.closeOpenedPlaylist()
            isLikedSongsBannerOpen -> libraryViewModel.closeLikedSongsBanner()
            else -> libraryViewModel.closeDownloadedSongsBanner()
        }
    }

    val librarySubView = when {
        openedPlaylist != null -> 3
        isLikedSongsBannerOpen -> 1
        isDownloadedSongsBannerOpen -> 2
        else -> 0
    }

    Crossfade(
        targetState = librarySubView,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "LibrarySubView"
    ) { subView ->
        when (subView) {
            1 -> {
                // Bug 11: All liked songs inside the expanded banner view
                LikedSongsBannerExpandedView(
                    likedSongs = likedSongs,
                    onBack = { libraryViewModel.closeLikedSongsBanner() },
                    onPlayAll = {
                        if (likedSongs.isNotEmpty()) {
                            onPlayTracks(likedSongs.map { it.toTrack() }, 0)
                        }
                    },
                    onShuffleAll = {
                        if (likedSongs.isNotEmpty()) {
                            onPlayTracks(likedSongs.map { it.toTrack() }.shuffled(), 0)
                        }
                    },
                    onPlayTrackAtIndex = { idx ->
                        if (likedSongs.isNotEmpty()) {
                            onPlayTracks(likedSongs.map { it.toTrack() }, idx)
                        }
                    },
                    onRemoveSong = { song -> libraryViewModel.unlikeSong(song.videoId) },
                    modifier = modifier
                )
            }
            2 -> {
                // Dedicated Downloaded Songs Expanded Banner View
                DownloadedSongsBannerExpandedView(
                    downloadedSongs = downloadedSongs,
                    onBack = { libraryViewModel.closeDownloadedSongsBanner() },
                    onPlayAll = {
                        if (downloadedSongs.isNotEmpty()) {
                            onPlayTracks(downloadedSongs.map { it.toTrack() }, 0)
                        }
                    },
                    onShuffleAll = {
                        if (downloadedSongs.isNotEmpty()) {
                            onPlayTracks(downloadedSongs.map { it.toTrack() }.shuffled(), 0)
                        }
                    },
                    onPlayTrackAtIndex = { idx ->
                        if (downloadedSongs.isNotEmpty()) {
                            onPlayTracks(downloadedSongs.map { it.toTrack() }, idx)
                        }
                    },
                    onDeleteSong = { song -> libraryViewModel.deleteDownload(song.videoId) },
                    onDeleteAll = { showClearDownloadsConfirm = true },
                    modifier = modifier
                )
            }
            3 -> {
                val activePlaylist = openedPlaylist
                if (activePlaylist != null) {
                    OpenedPlaylistExpandedView(
                        state = activePlaylist,
                        isMixEnabled = mixConfigs[activePlaylist.id]?.mixEnabled == true,
                        onBack = { libraryViewModel.closeOpenedPlaylist() },
                        onPlayAll = {
                            if (activePlaylist.tracks.isNotEmpty()) {
                                libraryViewModel.applyMixSettingsForTracks(activePlaylist.id, activePlaylist.tracks)
                                onPlayTracks(activePlaylist.tracks, 0)
                            }
                        },
                        onShuffleAll = {
                            if (activePlaylist.tracks.isNotEmpty()) {
                                val shuffled = activePlaylist.tracks.shuffled()
                                libraryViewModel.applyMixSettingsForTracks(activePlaylist.id, shuffled)
                                onPlayTracks(shuffled, 0)
                            }
                        },
                        onPlayTrackAtIndex = { idx ->
                            if (activePlaylist.tracks.isNotEmpty()) {
                                libraryViewModel.applyMixSettingsForTracks(activePlaylist.id, activePlaylist.tracks)
                                onPlayTracks(activePlaylist.tracks, idx)
                            }
                        },
                        onMixClick = if (activePlaylist.isLocal) {
                            { activeMixTarget = Triple(activePlaylist.id, activePlaylist.title, activePlaylist.tracks) }
                        } else null,
                        onRemoveTrack = if (activePlaylist.isLocal) {
                            { track -> libraryViewModel.removeTrackFromOpenedPlaylist(track.videoId) }
                        } else null,
                        modifier = modifier
                    )
                }
            }
            else -> {
                // Main Library overview
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(AppBackground)
                .statusBarsPadding()
                .padding(top = 12.dp)
        ) {
            // Screen Header
            Text(
                text = "Your Library",
                fontFamily = DinProFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )

            // Tab Row Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(LibraryTab.entries) { tab ->
                    val isSelected = tab == selectedTab
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color(0xFF1B1A23),
                        animationSpec = tween(160),
                        label = "LibraryTabBg"
                    )
                    val chipText by animateColorAsState(
                        targetValue = if (isSelected) Color.Black else Color(0xAAFFFFFF),
                        animationSpec = tween(160),
                        label = "LibraryTabText"
                    )
                    Surface(
                        shape = CircleShape,
                        color = chipBg,
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0x14FFFFFF)),
                        modifier = Modifier.clickable { libraryViewModel.selectTab(tab) }
                    ) {
                        Text(
                            text = tab.name.lowercase().replaceFirstChar { it.uppercase() },
                            fontFamily = DinProFamily,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = chipText,
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Body Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 190.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Listening Profile & Playlist Migration Quick Actions
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showTasteSheet = true },
                            shape = RoundedCornerShape(16.dp),
                            color = AppCardBackground,
                            border = AppCardBorder ?: BorderStroke(1.dp, Color(0x14FFFFFF))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = null,
                                        tint = RessoAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Profile",
                                        fontFamily = DinProFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Artists & Picks",
                                    fontFamily = DinProFamily,
                                    fontSize = 11.sp,
                                    color = Color(0x88FFFFFF)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showMigrationDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            color = AppCardBackground,
                            border = AppCardBorder ?: BorderStroke(1.dp, Color(0x14FFFFFF))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.SyncAlt,
                                        contentDescription = null,
                                        tint = Color(0xDDFFFFFF),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Import",
                                        fontFamily = DinProFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Spotify, YouTube, Text",
                                    fontFamily = DinProFamily,
                                    fontSize = 11.sp,
                                    color = Color(0x88FFFFFF)
                                )
                            }
                        }
                    }
                }

                // Bug 11: Hero Card for Liked Songs banner
                if (selectedTab == LibraryTab.ALL || selectedTab == LibraryTab.LIKED) {
                    item {
                        LikedSongsHeroCard(
                            count = likedSongs.size,
                            onClick = { libraryViewModel.openLikedSongsBanner() },
                            onPlayAll = {
                                if (likedSongs.isNotEmpty()) {
                                    onPlayTracks(likedSongs.map { it.toTrack() }, 0)
                                }
                            }
                        )
                    }
                }

                // Dedicated Hero Card for Downloaded Songs
                if (selectedTab == LibraryTab.ALL || selectedTab == LibraryTab.DOWNLOADS) {
                    item {
                        DownloadedSongsHeroCard(
                            count = downloadedSongs.size,
                            onClick = { libraryViewModel.openDownloadedSongsBanner() },
                            onPlayAll = {
                                if (downloadedSongs.isNotEmpty()) {
                                    onPlayTracks(downloadedSongs.map { it.toTrack() }, 0)
                                }
                            }
                        )
                    }
                }

                // YouTube Music remote library section (collapsible via arrow button)
                if (selectedTab == LibraryTab.ALL || selectedTab == LibraryTab.PLAYLISTS) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { isYtPlaylistsExpanded = !isYtPlaylistsExpanded }
                                .padding(top = 8.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "YouTube Music",
                                    fontFamily = DinProFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Synced",
                                    fontFamily = DinProFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0x77FFFFFF)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (ytPlaylists.isNotEmpty()) {
                                    Text(
                                        text = "${ytPlaylists.size} playlists",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        color = Color(0x88FFFFFF)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                val chevronRotation by animateFloatAsState(
                                    targetValue = if (isYtPlaylistsExpanded) 180f else 0f,
                                    animationSpec = tween(200),
                                    label = "YtArrowRotation"
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (isYtPlaylistsExpanded) "Hide YouTube Playlists" else "Show YouTube Playlists",
                                    tint = Color(0xCCFFFFFF),
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer { rotationZ = chevronRotation }
                                )
                            }
                        }
                    }

                    item(key = "yt_playlists_collapse") {
                        AnimatedVisibility(
                            visible = isYtPlaylistsExpanded,
                            enter = expandVertically(tween(220, easing = FastOutSlowInEasing)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (ytPlaylists.isNotEmpty()) {
                                    ytPlaylists.forEach { ytPlaylist ->
                                        val isItemLoading = loadingYtPlaylistId == ytPlaylist.browseId
                                        YtPlaylistListItem(
                                            playlist = ytPlaylist,
                                            isLoading = isItemLoading,
                                            onOpen = { libraryViewModel.openYtPlaylist(ytPlaylist) },
                                            onPlay = {
                                                loadingYtPlaylistId = ytPlaylist.browseId
                                                libraryViewModel.playYtPlaylist(ytPlaylist) { tracks ->
                                                    loadingYtPlaylistId = null
                                                    if (tracks.isNotEmpty()) {
                                                        onPlayTracks(tracks, 0)
                                                    }
                                                }
                                            }
                                        )
                                    }
                                } else if (selectedTab == LibraryTab.PLAYLISTS) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = AppCardBackground,
                                        border = AppCardBorder ?: BorderStroke(1.dp, Color(0x14FFFFFF)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "No YouTube Music Playlists",
                                                fontFamily = DinProFamily,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Sign in to your YouTube Music account in Settings to sync your cloud library.",
                                                fontFamily = DinProFamily,
                                                fontSize = 12.sp,
                                                color = Color(0x88FFFFFF),
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Local Playlists Section
                if (selectedTab == LibraryTab.ALL || selectedTab == LibraryTab.PLAYLISTS) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your Playlists",
                                fontFamily = DinProFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1F1E28),
                                border = BorderStroke(1.dp, Color(0x1EFFFFFF)),
                                modifier = Modifier.clickable { showCreatePlaylistDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "New Playlist",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "New Playlist",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    if (localPlaylists.isNotEmpty()) {
                        items(localPlaylists, key = { it.id }) { playlist ->
                            val mixId = "local_${playlist.id}"
                            val isMixEnabled = mixConfigs[mixId]?.mixEnabled == true
                            PlaylistListItem(
                                playlist = playlist,
                                isMixEnabled = isMixEnabled,
                                onOpen = { libraryViewModel.openLocalPlaylist(playlist) },
                                onMixClick = {
                                    libraryViewModel.getLocalPlaylistTracks(playlist) { tracks ->
                                        activeMixTarget = Triple(mixId, playlist.title, tracks)
                                    }
                                },
                                onDelete = { playlistToDelete = playlist },
                                onPlay = {
                                    libraryViewModel.playLocalPlaylist(playlist) { tracks ->
                                        if (tracks.isNotEmpty()) {
                                            onPlayTracks(tracks, 0)
                                        }
                                    }
                                }
                            )
                        }
                    } else {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AppCardBackground,
border = AppCardBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showCreatePlaylistDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF22212B)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = RessoAccent,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "Create Your First Playlist",
                                            fontFamily = DinProFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Tap here to start organizing your favorite songs",
                                            fontFamily = DinProFamily,
                                            fontSize = 12.sp,
                                            color = Color(0x88FFFFFF)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Downloads Section (Overview when DOWNLOADS tab selected)
                if (selectedTab == LibraryTab.DOWNLOADS) {
                    if (downloadedSongs.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "All Downloaded Songs (${downloadedSongs.size})",
                                    fontFamily = DinProFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0x22FF4D4F),
                                    modifier = Modifier.clickable { showClearDownloadsConfirm = true }
                                ) {
                                    Text(
                                        text = "Clear All",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF4D4F),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        items(downloadedSongs) { song ->
                            val songIndex = downloadedSongs.indexOf(song).coerceAtLeast(0)
                            SongListItem(
                                song = song,
                                onPlay = { onPlayTracks(downloadedSongs.map { it.toTrack() }, songIndex) },
                                onDelete = { libraryViewModel.deleteDownload(song.videoId) }
                            )
                        }
                    } else {
                        item {
                            EmptyLibraryState(
                                icon = Icons.Default.Download,
                                title = "No downloads found",
                                subtitle = "Downloaded songs for offline playback will appear here"
                            )
                        }
                    }
                }
            }
        }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            onCreate = { name ->
                libraryViewModel.createPlaylist(name)
            }
        )
    }

    val deleteTarget = playlistToDelete
    if (deleteTarget != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { playlistToDelete = null },
            containerColor = AppCardBackground,
            title = {
                Text(
                    text = "Delete \"${deleteTarget.title}\"?",
                    fontFamily = DinProFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "This removes the playlist from your library. Downloaded tracks remain saved.",
                    fontFamily = DinProFamily,
                    fontSize = 14.sp,
                    color = Color(0xBBFFFFFF)
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        libraryViewModel.deletePlaylist(deleteTarget.id)
                        playlistToDelete = null
                    }
                ) {
                    Text(
                        text = "Delete",
                        fontFamily = DinProFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF4D4F)
                    )
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { playlistToDelete = null }
                ) {
                    Text(
                        text = "Cancel",
                        fontFamily = DinProFamily,
                        color = Color(0xCCFFFFFF)
                    )
                }
            }
        )
    }

    if (showClearDownloadsConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showClearDownloadsConfirm = false },
            containerColor = AppCardBackground,
            title = {
                Text(
                    text = "Remove All Offline Downloads?",
                    fontFamily = DinProFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "This will delete all ${downloadedSongs.size} downloaded ${if (downloadedSongs.size == 1) "track" else "tracks"} from offline storage. Liked songs and playlists are kept.",
                    fontFamily = DinProFamily,
                    fontSize = 14.sp,
                    color = Color(0xBBFFFFFF)
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        showClearDownloadsConfirm = false
                        libraryViewModel.deleteAllDownloads()
                    }
                ) {
                    Text(
                        text = "Remove All",
                        fontFamily = DinProFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF4D4F)
                    )
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showClearDownloadsConfirm = false }
                ) {
                    Text(
                        text = "Cancel",
                        fontFamily = DinProFamily,
                        color = Color(0xCCFFFFFF)
                    )
                }
            }
        )
    }

    if (showTasteSheet) {
        TasteBottomSheet(
            sheetState = tasteSheetState,
            onDismissRequest = { showTasteSheet = false },
            onPlayTrack = { track ->
                showTasteSheet = false
                onPlayTrack(track)
            },
            onPlayAllRecommendations = { tracks ->
                showTasteSheet = false
                if (tracks.isNotEmpty()) {
                    onPlayTracks(tracks, 0)
                }
            }
        )
    }

    if (showMigrationDialog) {
        PlaylistMigrationDialog(
            onDismissRequest = { showMigrationDialog = false },
            onMigrationComplete = {
                showMigrationDialog = false
            }
        )
    }

    // Spotify-Style Playlist Mix Sheet
    val mixTarget = activeMixTarget
    if (mixTarget != null) {
        val (mixPlaylistId, mixTitle, mixTracks) = mixTarget
        val currentSettings = mixConfigs[mixPlaylistId]
            ?: com.kazatune.mix.PlaylistMixSettings(playlistId = mixPlaylistId)
        PlaylistMixSheet(
            playlistTitle = mixTitle,
            tracks = mixTracks,
            settings = currentSettings,
            trackAudioMeta = trackAudioMeta,
            onDismissRequest = { activeMixTarget = null },
            onUpdateSettings = { updated -> libraryViewModel.updatePlaylistMix(updated) },
            onSetPairTransition = { fromId, toId, transition ->
                libraryViewModel.setPairTransition(mixPlaylistId, fromId, toId, transition)
            },
            onPlayMixed = {
                if (mixTracks.isNotEmpty()) {
                    libraryViewModel.applyMixSettingsForTracks(mixPlaylistId, mixTracks)
                    onPlayTracks(mixTracks, 0)
                }
            },
            onShareMixedJson = {
                libraryViewModel.exportMixedPlaylist(mixTitle, mixTracks, mixPlaylistId)
            }
        )
    }
}

/**
 * Bug 11: Dedicated expanded view when user opens the Liked Songs banner.
 * Displays all liked songs contained cleanly within the banner view.
 */
@Composable
fun LikedSongsBannerExpandedView(
    likedSongs: List<SongEntity>,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onPlayTrack: (Track) -> Unit = {},
    onPlayTrackAtIndex: (Int) -> Unit = { idx -> onPlayTrack(likedSongs[idx].toTrack()) },
    onRemoveSong: (SongEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        // Top navigation bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Liked Songs",
                    fontFamily = DinProFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${likedSongs.size} ${if (likedSongs.size == 1) "track" else "tracks"} saved",
                    fontFamily = DinProFamily,
                    fontSize = 12.sp,
                    color = Color(0x99FFFFFF)
                )
            }
        }

        // Compact Header Banner Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AppCardBackground,
            border = AppCardBorder ?: BorderStroke(1.dp, RessoAccent.copy(alpha = 0.22f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                RessoAccent.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(RessoAccent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = RessoAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (likedSongs.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CompactBannerPill(
                                    text = "Shuffle",
                                    icon = Icons.Default.Shuffle,
                                    containerColor = Color(0x1EFFFFFF),
                                    contentColor = Color.White,
                                    onClick = onShuffleAll
                                )
                                CompactBannerPill(
                                    text = "Play All",
                                    icon = Icons.Default.PlayArrow,
                                    containerColor = Color.White,
                                    contentColor = Color.Black,
                                    onClick = onPlayAll
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Your Favorited Tracks",
                        fontFamily = DinProFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${likedSongs.size} ${if (likedSongs.size == 1) "track" else "tracks"} saved",
                        fontFamily = DinProFamily,
                        fontSize = 12.sp,
                        color = Color(0x99FFFFFF)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tracks List inside the banner view
        if (likedSongs.isEmpty()) {
            EmptyLibraryState(
                icon = Icons.Default.Favorite,
                title = "No liked tracks yet",
                subtitle = "Heart tracks in the Skim feed to add them inside this banner"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 190.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(likedSongs) { song ->
                    val songIndex = likedSongs.indexOf(song).coerceAtLeast(0)
                    SongListItem(
                        song = song,
                        onPlay = { onPlayTrackAtIndex(songIndex) },
                        onDelete = { onRemoveSong(song) }
                    )
                }
            }
        }
    }
}

/**
 * Liked Songs Hero Card shown on the main library overview.
 * Clicking this banner expands to show all liked songs inside it.
 */
@Composable
fun LikedSongsHeroCard(
    count: Int,
    onClick: () -> Unit,
    onPlayAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AppCardBackground,
        border = AppCardBorder ?: BorderStroke(1.dp, Color(0x14FFFFFF)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RessoAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = RessoAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Liked Songs",
                            fontFamily = DinProFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "$count ${if (count == 1) "track" else "tracks"} saved",
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            color = Color(0x99FFFFFF)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (count > 0) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0x18FFFFFF),
                            border = BorderStroke(1.dp, Color(0x1EFFFFFF)),
                            modifier = Modifier.clickable(onClick = onPlayAll)
                        ) {
                            Box(
                                modifier = Modifier.size(34.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play Liked Songs",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Liked Songs",
                        tint = Color(0x77FFFFFF),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

/**
 * Dedicated Downloaded Songs Hero Card shown on the library overview.
 */
@Composable
fun DownloadedSongsHeroCard(
    count: Int,
    onClick: () -> Unit,
    onPlayAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AppCardBackground,
        border = AppCardBorder ?: BorderStroke(1.dp, Color(0x14FFFFFF)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x18FFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Downloaded Songs",
                            fontFamily = DinProFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "$count ${if (count == 1) "track" else "tracks"} offline",
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            color = Color(0x99FFFFFF)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (count > 0) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0x18FFFFFF),
                            border = BorderStroke(1.dp, Color(0x1EFFFFFF)),
                            modifier = Modifier.clickable(onClick = onPlayAll)
                        ) {
                            Box(
                                modifier = Modifier.size(34.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play Downloaded Songs",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Downloaded Songs",
                        tint = Color(0x77FFFFFF),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

/**
 * Dedicated expanded banner view for all offline downloaded songs with individual and batch delete support.
 */
@Composable
fun DownloadedSongsBannerExpandedView(
    downloadedSongs: List<SongEntity>,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onPlayTrack: (Track) -> Unit = {},
    onPlayTrackAtIndex: (Int) -> Unit = { idx -> onPlayTrack(downloadedSongs[idx].toTrack()) },
    onDeleteSong: (SongEntity) -> Unit,
    onDeleteAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        // Top navigation bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Downloaded Songs",
                    fontFamily = DinProFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${downloadedSongs.size} tracks offline",
                    fontFamily = DinProFamily,
                    fontSize = 12.sp,
                    color = Color(0x99FFFFFF)
                )
            }
            if (downloadedSongs.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0x22FF4D4F),
                    modifier = Modifier.clickable { onDeleteAll() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Clear All",
                            tint = Color(0xFFFF4D4F),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Clear All",
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFF4D4F)
                        )
                    }
                }
            }
        }

        // Compact Header Banner Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AppCardBackground,
            border = AppCardBorder ?: BorderStroke(1.dp, Color(0x1EFFFFFF)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0x18FFFFFF),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0x1EFFFFFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (downloadedSongs.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CompactBannerPill(
                                    text = "Shuffle",
                                    icon = Icons.Default.Shuffle,
                                    containerColor = Color(0x1EFFFFFF),
                                    contentColor = Color.White,
                                    onClick = onShuffleAll
                                )
                                CompactBannerPill(
                                    text = "Play All",
                                    icon = Icons.Default.PlayArrow,
                                    containerColor = Color.White,
                                    contentColor = Color.Black,
                                    onClick = onPlayAll
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Offline Downloads",
                        fontFamily = DinProFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${downloadedSongs.size} ${if (downloadedSongs.size == 1) "track" else "tracks"} offline",
                        fontFamily = DinProFamily,
                        fontSize = 12.sp,
                        color = Color(0x99FFFFFF)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tracks List inside the banner view
        if (downloadedSongs.isEmpty()) {
            EmptyLibraryState(
                icon = Icons.Default.Download,
                title = "No downloaded tracks yet",
                subtitle = "Download songs in the Skim player to listen offline without internet"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 190.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(downloadedSongs) { song ->
                    val songIndex = downloadedSongs.indexOf(song).coerceAtLeast(0)
                    SongListItem(
                        song = song,
                        onPlay = { onPlayTrackAtIndex(songIndex) },
                        onDelete = { onDeleteSong(song) }
                    )
                }
            }
        }
    }
}

/**
 * YouTube Music Playlist Item for displaying remote YouTube playlists
 */
@Composable
fun YtPlaylistListItem(
    playlist: PlaylistsResult,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    val thumbnailUrl = playlist.thumbnails.lastOrNull()?.url

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = AppCardBackground,
        border = AppCardBorder ?: BorderStroke(1.dp, Color(0x14FFFFFF)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = !isLoading) { onOpen() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF262530)),
                contentAlignment = Alignment.Center
            ) {
                if (!thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = thumbnailUrl,
                        contentDescription = playlist.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(54.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = null,
                        tint = RessoAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.title,
                    fontFamily = DinProFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = buildString {
                        if (playlist.itemCount.isNotBlank()) append("${playlist.itemCount} tracks")
                        if (playlist.author.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(playlist.author)
                        }
                    }.ifBlank { "YouTube Music Playlist" },
                    fontFamily = DinProFamily,
                    fontSize = 12.sp,
                    color = Color(0x99FFFFFF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onPlay,
                enabled = !isLoading,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2B2A36))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = RessoAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Playlist",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactBannerPill(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(30.dp)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = contentColor,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontFamily = DinProFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = contentColor
        )
    }
}

@Composable
fun SongListItem(
    song: SongEntity,
    onPlay: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val artistName = song.artistName?.joinToString(", ") ?: ""

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AppCardBackground,
        border = AppCardBorder ?: BorderStroke(1.dp, Color(0x14FFFFFF)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onPlay() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Artwork
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF262530)),
                contentAlignment = Alignment.Center
            ) {
                if (!song.thumbnails.isNullOrBlank()) {
                    AsyncImage(
                        model = song.thumbnails,
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(50.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color(0x66FFFFFF),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Metadata
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    fontFamily = DinProFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = artistName.ifBlank { "Unknown Artist" },
                    fontFamily = DinProFamily,
                    fontSize = 12.sp,
                    color = Color(0x99FFFFFF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Duration
            if (song.duration.isNotBlank()) {
                Text(
                    text = song.duration,
                    fontFamily = DinProFamily,
                    fontSize = 12.sp,
                    color = Color(0x66FFFFFF),
                    modifier = Modifier.padding(end = 6.dp)
                )
            }

            // Delete button if available
            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Remove",
                        tint = Color(0x88FFFFFF),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            IconButton(
                onClick = onPlay,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun PlaylistListItem(
    playlist: LocalPlaylistEntity,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
    isMixEnabled: Boolean = false,
    onMixClick: () -> Unit = {},
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AppCardBackground,
        border = AppCardBorder ?: BorderStroke(1.dp, Color(0x14FFFFFF)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpen() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF262530)),
                contentAlignment = Alignment.Center
            ) {
                if (!playlist.thumbnail.isNullOrBlank()) {
                    AsyncImage(
                        model = playlist.thumbnail,
                        contentDescription = playlist.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(50.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = null,
                        tint = RessoAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.title,
                    fontFamily = DinProFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${playlist.tracks?.size ?: 0} tracks",
                    fontFamily = DinProFamily,
                    fontSize = 12.sp,
                    color = Color(0x99FFFFFF)
                )
            }

            IconButton(
                onClick = onMixClick,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isMixEnabled) RessoAccent.copy(alpha = 0.16f) else Color.Transparent)
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = "Playlist Mix",
                    tint = if (isMixEnabled) RessoAccent else Color(0x99FFFFFF),
                    modifier = Modifier.size(18.dp)
                )
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Playlist",
                        tint = Color(0x88FFFFFF),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = onPlay,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0x18FFFFFF))
                    .border(1.dp, Color(0x1EFFFFFF), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play Playlist",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyLibraryState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFF1C1B24)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0x44FFFFFF),
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            fontFamily = DinProFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            fontFamily = DinProFamily,
            fontSize = 13.sp,
            color = Color(0x66FFFFFF),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun OpenedPlaylistExpandedView(
    state: OpenedPlaylistState,
    isMixEnabled: Boolean,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onPlayTrackAtIndex: (Int) -> Unit,
    onMixClick: (() -> Unit)? = null,
    onRemoveTrack: ((Track) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.title,
                    fontFamily = DinProFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = state.subtitle,
                    fontFamily = DinProFamily,
                    fontSize = 12.sp,
                    color = Color(0x99FFFFFF)
                )
            }
            if (onMixClick != null) {
                IconButton(
                    onClick = onMixClick,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isMixEnabled) RessoAccent.copy(alpha = 0.16f) else Color(0x14FFFFFF))
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = "Playlist Mix",
                        tint = if (isMixEnabled) RessoAccent else Color(0xCCFFFFFF),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (state.tracks.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactBannerPill(
                    text = "Shuffle",
                    icon = Icons.Default.Shuffle,
                    containerColor = Color(0x1AFFFFFF),
                    contentColor = Color.White,
                    onClick = onShuffleAll
                )
                CompactBannerPill(
                    text = "Play All",
                    icon = Icons.Default.PlayArrow,
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    onClick = onPlayAll
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SkimWaveLoader(label = "Loading tracks")
                }
            }
            state.tracks.isEmpty() -> {
                EmptyLibraryState(
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    title = "This playlist is empty",
                    subtitle = "Add songs from Search or the player menu"
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 190.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(state.tracks) { idx, track ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AppCardBackground,
                            border = AppCardBorder ?: BorderStroke(1.dp, Color(0x14FFFFFF)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayTrackAtIndex(idx) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF262530)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val thumb = track.thumbnails?.lastOrNull()?.url
                                    if (!thumb.isNullOrBlank()) {
                                        AsyncImage(
                                            model = thumb,
                                            contentDescription = track.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(48.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.MusicNote,
                                            contentDescription = null,
                                            tint = Color(0x66FFFFFF),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        fontFamily = DinProFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = track.artists?.joinToString(", ") { it.name ?: "" }
                                            ?.ifBlank { "Unknown Artist" } ?: "Unknown Artist",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        color = Color(0x99FFFFFF),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (onRemoveTrack != null) {
                                    IconButton(
                                        onClick = { onRemoveTrack(track) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Remove from playlist",
                                            tint = Color(0x88FFFFFF),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onPlayTrackAtIndex(idx) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
