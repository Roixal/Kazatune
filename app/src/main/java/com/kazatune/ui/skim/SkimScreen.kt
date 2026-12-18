package com.kazatune.ui.skim

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import com.kazatune.ui.component.AddToPlaylistBottomSheet
import com.kazatune.ui.component.AppleMusicScrubber
import com.kazatune.ui.component.CreatePlaylistDialog
import com.kazatune.ui.component.SkimWaveIndicator
import com.kazatune.ui.component.SkimWaveLoader
import com.kazatune.ui.component.SleepTimerBottomSheet
import androidx.compose.animation.Crossfade
import com.maxrave.domain.mediaservice.handler.RepeatState
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import com.kazatune.ui.theme.LiquidGlassCard
import com.kazatune.ui.theme.LiquidGlassColors
import com.kazatune.ui.theme.LiquidGlassPill
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kazatune.ui.comments.CommentBottomSheet
import com.kazatune.ui.component.DynamicFluidMesh
import com.kazatune.ui.component.EqualizerBottomSheet
import com.kazatune.ui.player.AestheticLyricsScreen
import com.kazatune.ui.player.AppleMusicPlayerView
import com.kazatune.ui.player.PaintMixArtworkTransition
import com.kazatune.ui.player.SyncedLyricsOverlay
import com.kazatune.ui.player.VinylDisc
import com.kazatune.ui.theme.AppBackground
import com.kazatune.ui.theme.DinProFamily
import com.kazatune.ui.theme.RessoAccent
import com.kazatune.viewmodel.CommentViewModel
import com.kazatune.viewmodel.SettingsViewModel
import com.kazatune.viewmodel.SkimTab
import com.kazatune.viewmodel.SkimViewModel
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.canvas.CanvasResult
import com.maxrave.domain.data.model.metadata.Lyrics
import com.maxrave.domain.data.model.ui.ScreenSizeInfo
import com.maxrave.media3.ui.MediaPlayerView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkimScreen(
    skimViewModel: SkimViewModel = koinViewModel(),
    commentViewModel: CommentViewModel = koinViewModel(),
    settingsViewModel: SettingsViewModel = koinViewModel(),
    onFullscreenLyricsChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tracks by skimViewModel.tracks.collectAsStateWithLifecycle()
    val skimTab by skimViewModel.skimTab.collectAsStateWithLifecycle()
    val currentIndex by skimViewModel.currentIndex.collectAsStateWithLifecycle()
    val controlState by skimViewModel.controlState.collectAsStateWithLifecycle()
    val isPlaying = controlState.isPlaying

    val currentPositionMs by skimViewModel.currentPositionMs.collectAsStateWithLifecycle()
    val totalDurationMs by skimViewModel.totalDurationMs.collectAsStateWithLifecycle()
    val lyrics by skimViewModel.currentLyrics.collectAsStateWithLifecycle()
    val canvas by skimViewModel.currentCanvas.collectAsStateWithLifecycle()
    val likedVideoIds by skimViewModel.likedVideoIds.collectAsStateWithLifecycle()
    val downloadedVideoIds by skimViewModel.downloadedVideoIds.collectAsStateWithLifecycle()
    val downloadingVideoIds by skimViewModel.downloadingVideoIds.collectAsStateWithLifecycle()
    val showDiscRefreshTip by skimViewModel.showDiscRefreshTip.collectAsStateWithLifecycle()
    val sponsorBlockToast by skimViewModel.sponsorBlockToast.collectAsStateWithLifecycle()
    val lyricsOffsetMs by skimViewModel.lyricsOffsetMs.collectAsStateWithLifecycle()
    val isRefreshing by skimViewModel.isRefreshing.collectAsStateWithLifecycle()
    val sleepTimerState by skimViewModel.sleepTimerState.collectAsStateWithLifecycle()
    val repeatState by skimViewModel.repeatState.collectAsStateWithLifecycle()
    val localPlaylists by skimViewModel.localPlaylists.collectAsStateWithLifecycle()
    val djTransitionState by skimViewModel.djTransitionState.collectAsStateWithLifecycle()

    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var showAddToPlaylistSheet by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showEqualizerSheet by remember { mutableStateOf(false) }

    val equalizerEnabled by settingsViewModel.equalizerEnabled.collectAsStateWithLifecycle()
    val equalizerPreset by settingsViewModel.equalizerPreset.collectAsStateWithLifecycle()
    val equalizerBands by settingsViewModel.equalizerBands.collectAsStateWithLifecycle()
    val equalizerBassBoost by settingsViewModel.equalizerBassBoost.collectAsStateWithLifecycle()
    val isTrueShuffle by skimViewModel.isTrueShuffle.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val comments by commentViewModel.comments.collectAsStateWithLifecycle()
    val isCommentsLoading by commentViewModel.isLoading.collectAsStateWithLifecycle()

    var showCommentsSheet by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showMoreMenuSheet by remember { mutableStateOf(false) }
    var showLyricShareDialog by remember { mutableStateOf(false) }
    var isFullscreenLyrics by remember { mutableStateOf(false) }

    LaunchedEffect(isFullscreenLyrics) {
        onFullscreenLyricsChange(isFullscreenLyrics)
    }

    LaunchedEffect(showDiscRefreshTip) {
        if (showDiscRefreshTip) {
            delay(3000)
            skimViewModel.dismissDiscRefreshTip()
        }
    }

    BackHandler(enabled = isFullscreenLyrics) {
        isFullscreenLyrics = false
    }

    val commentSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val queueSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val moreMenuSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    // Feedback pulse animation on Play/Pause
    var playPausePulseVisible by remember { mutableStateOf(false) }
    var playPausePulseIcon by remember { mutableStateOf(Icons.Default.PlayArrow) }
    val coroutineScope = rememberCoroutineScope()

    fun triggerPlayPause() {
        playPausePulseIcon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow
        playPausePulseVisible = true
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        skimViewModel.togglePlayPause()
        coroutineScope.launch {
            delay(500)
            playPausePulseVisible = false
        }
    }

    val currentTrack = tracks.getOrNull(currentIndex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Landscape / Tablet Split Player vs Apple Music Player Skin vs Discover Swipe Feed
        val displayMode = when {
            isLandscape && currentTrack != null -> 0
            skimTab == SkimTab.PLAYER && currentTrack != null -> 1
            else -> 2
        }
        AnimatedContent(
            targetState = displayMode,
            transitionSpec = {
                (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.97f, animationSpec = tween(220))) togetherWith
                    fadeOut(tween(150))
            },
            label = "SkimDisplayMode"
        ) { mode ->
            when (mode) {
                0 -> {
                    val activeTrack = currentTrack ?: tracks.firstOrNull()
                    if (activeTrack != null) {
                        SkimLandscapePlayer(
                            track = activeTrack,
                            isPlaying = isPlaying,
                            currentPositionMs = currentPositionMs,
                            totalDurationMs = totalDurationMs,
                            lyrics = lyrics,
                            isLiked = likedVideoIds.contains(activeTrack.videoId),
                            lyricsOffsetMs = lyricsOffsetMs,
                            onTogglePlayPause = { triggerPlayPause() },
                            onPrevious = { skimViewModel.skipToPrevious() },
                            onNext = { skimViewModel.skipToNext() },
                            onToggleLike = { skimViewModel.toggleLike(activeTrack) },
                            onAdjustLyricsOffset = { delta -> skimViewModel.adjustLyricsOffset(delta) },
                            onResetLyricsOffset = { skimViewModel.resetLyricsOffset() },
                            onSeek = { pos -> skimViewModel.seekTo(pos) },
                            onReload = { skimViewModel.reloadTrack(activeTrack) }
                        )
                    }
                }
                1 -> {
                    val activeTrack = currentTrack ?: tracks.firstOrNull()
                    if (activeTrack != null) {
                        val outgoingArtworkForTransition = if (
                            djTransitionState.isTransitioning &&
                            djTransitionState.djMode &&
                            activeTrack.videoId == djTransitionState.incomingMediaId
                        ) {
                            tracks.firstOrNull { it.videoId == djTransitionState.outgoingMediaId }
                                ?.thumbnails?.lastOrNull()?.url
                        } else null
                        AppleMusicPlayerView(
                            track = activeTrack,
                            isPlaying = isPlaying,
                            isLiked = likedVideoIds.contains(activeTrack.videoId),
                            currentPositionMs = currentPositionMs,
                            totalDurationMs = totalDurationMs,
                            onTogglePlayPause = { triggerPlayPause() },
                            onPrevious = { skimViewModel.skipToPrevious() },
                            onNext = { skimViewModel.skipToNext() },
                            onSeek = { pos -> skimViewModel.seekTo(pos) },
                            onToggleLike = { skimViewModel.toggleLike(activeTrack) },
                            onMoreClick = { showMoreMenuSheet = true },
                            onToggleLyrics = { isFullscreenLyrics = !isFullscreenLyrics },
                            onHookClick = { skimViewModel.jumpToHook(activeTrack) },
                            onQueueClick = { showQueueSheet = true },
                            onReload = { skimViewModel.reloadTrack(activeTrack) },
                            djTransitionProgress = if (outgoingArtworkForTransition != null) djTransitionState.progress else null,
                            outgoingArtworkUrl = outgoingArtworkForTransition
                        )
                    }
                }
                else -> {
                    // Discover: Vertical Pager Feed with smooth transition out of launch wave loader
                    Crossfade(
                        targetState = tracks.isEmpty(),
                        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                        label = "FeedLoadCrossfade"
                    ) { isEmpty ->
                        if (isEmpty) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                SkimWaveLoader(label = "Tuning your mix")
                            }
                        } else {
                val pagerState = rememberPagerState(
                    initialPage = currentIndex.coerceIn(0, maxOf(0, tracks.size - 1)),
                    pageCount = { tracks.size }
                )

                // Instantly sync pager to currently playing track whenever entering SkimScreen
                val latestTracks by rememberUpdatedState(tracks)
                val latestIndex by rememberUpdatedState(currentIndex)
                val currentTrackId = currentTrack?.videoId
                var lastSyncedTrackId by remember { mutableStateOf(currentTrackId) }
                var isProgrammaticScroll by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    val activeIndex = skimViewModel.currentIndex.value
                    if (activeIndex in tracks.indices && pagerState.currentPage != activeIndex) {
                        isProgrammaticScroll = true
                        try {
                            pagerState.scrollToPage(activeIndex)
                        } finally {
                            isProgrammaticScroll = false
                        }
                    }
                }

                // Sync pager to currentIndex changes (snap cleanly when queue trim shifts index)
                LaunchedEffect(currentIndex, currentTrackId) {
                    if (currentIndex in tracks.indices && pagerState.currentPage != currentIndex) {
                        isProgrammaticScroll = true
                        try {
                            val onlyIndexShifted = currentTrackId != null && currentTrackId == lastSyncedTrackId
                            if (onlyIndexShifted || kotlin.math.abs(pagerState.currentPage - currentIndex) > 1) {
                                pagerState.scrollToPage(currentIndex)
                            } else {
                                pagerState.animateScrollToPage(currentIndex)
                            }
                        } finally {
                            isProgrammaticScroll = false
                        }
                    }
                    lastSyncedTrackId = currentTrackId
                }

                // Smooth Settled Swipe: starts playback only when user completes swipe gesture
                LaunchedEffect(pagerState) {
                    snapshotFlow { pagerState.settledPage }
                        .distinctUntilChanged()
                        .collect { settled ->
                            if (!isProgrammaticScroll &&
                                settled in latestTracks.indices &&
                                settled != latestIndex
                            ) {
                                skimViewModel.onPageSettled(settled)
                            }
                        }
                }

                VerticalPager(
                    state = pagerState,
                    userScrollEnabled = !isFullscreenLyrics,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val track = tracks[page]
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                        .coerceIn(-1f, 1f)
                    val absOffset = kotlin.math.abs(pageOffset)
                    val outgoingArtworkForTransition = if (
                        djTransitionState.isTransitioning &&
                        djTransitionState.djMode &&
                        track.videoId == djTransitionState.incomingMediaId
                    ) {
                        tracks.firstOrNull { it.videoId == djTransitionState.outgoingMediaId }
                            ?.thumbnails?.lastOrNull()?.url
                    } else null
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val s = 1f - 0.045f * absOffset
                                scaleX = s
                                scaleY = s
                                alpha = 1f - 0.16f * absOffset
                            }
                    ) {
                        SkimPageCard(
                        track = track,
                        isPlaying = isPlaying && page == pagerState.currentPage,
                        currentPositionMs = currentPositionMs,
                        totalDurationMs = totalDurationMs,
                        lyrics = if (page == pagerState.currentPage) lyrics else null,
                        canvas = if (page == pagerState.currentPage) canvas else null,
                        isLiked = likedVideoIds.contains(track.videoId),
                        isDownloaded = downloadedVideoIds.contains(track.videoId),
                        isDownloading = downloadingVideoIds.contains(track.videoId),
                        isFullscreenLyrics = isFullscreenLyrics,
                        showDiscRefreshTip = showDiscRefreshTip && page == pagerState.currentPage,
                        djTransitionProgress = if (outgoingArtworkForTransition != null) djTransitionState.progress else null,
                        outgoingArtworkUrl = outgoingArtworkForTransition,
                        onToggleLyricsFullscreen = { isFullscreenLyrics = !isFullscreenLyrics },
                        onToggleLike = { skimViewModel.toggleLike(track) },
                        onToggleDownload = { skimViewModel.toggleDownload(track) },
                        onTogglePlayPause = { triggerPlayPause() },
                        onHookClick = { skimViewModel.jumpToHook(track) },
                        onCommentsClick = {
                            commentViewModel.loadComments(track.videoId)
                            showCommentsSheet = true
                        },
                        onQueueClick = { showQueueSheet = true },
                        repeatState = repeatState,
                        onToggleRepeat = { skimViewModel.toggleRepeat() },
                        onSeek = { positionMs -> skimViewModel.seekTo(positionMs) },
                        onReload = {
                            skimViewModel.dismissDiscRefreshTip()
                            skimViewModel.reloadTrack(track)
                        }
                    )
                    }
                }
                        }
                    }
                }
            }
        }

        // Floating SponsorBlock Notification Pill
        LaunchedEffect(sponsorBlockToast) {
            if (sponsorBlockToast != null) {
                delay(2500)
                skimViewModel.dismissSponsorBlockToast()
            }
        }

        AnimatedVisibility(
            visible = sponsorBlockToast != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp)
        ) {
            LiquidGlassPill(
                onClick = { skimViewModel.dismissSponsorBlockToast() },
                backgroundColor = LiquidGlassColors.GlassSurfaceDark,
                borderBrush = LiquidGlassColors.GlassBorderBrush
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(RessoAccent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = sponsorBlockToast ?: "",
                        fontFamily = DinProFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }

        // Animated Play/Pause Center Splash Indicator
        AnimatedVisibility(
            visible = playPausePulseVisible,
            enter = scaleIn(initialScale = 0.7f) + fadeIn(),
            exit = scaleOut(targetScale = 1.3f) + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0x88000000)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = playPausePulseIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        // Centered Minimal Feed Refresh Indicator
        AnimatedVisibility(
            visible = isRefreshing,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            LiquidGlassCard(
                shape = RoundedCornerShape(20.dp),
                backgroundColor = LiquidGlassColors.GlassSurfaceDark,
                borderBrush = LiquidGlassColors.GlassBorderBrush
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkimWaveIndicator(modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Refreshing feed",
                        fontFamily = DinProFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }

        // Top Navigation Header: [Skim] [For You | Explore | Moods] [More (...)]
        // Hidden in landscape mode so the horizontal player remains unobstructed
        if (!isLandscape) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Clean "Skim" wordmark
                    Text(
                        text = "Skim",
                        fontFamily = DinProFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )

                    // Center: "Discover" | "Player" Skin Toggle
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x38000000))
                            .border(0.75.dp, Color(0x1EFFFFFF), RoundedCornerShape(20.dp))
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val discoverSelected = skimTab == SkimTab.FOR_YOU
                        val discoverBg by animateColorAsState(
                            targetValue = if (discoverSelected) Color(0x3DFFFFFF) else Color.Transparent,
                            animationSpec = tween(180),
                            label = "DiscoverTabBg"
                        )
                        val discoverTextColor by animateColorAsState(
                            targetValue = if (discoverSelected) Color.White else Color(0x88FFFFFF),
                            animationSpec = tween(180),
                            label = "DiscoverTabText"
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(discoverBg)
                                .clickable { skimViewModel.selectSkimTab(SkimTab.FOR_YOU) }
                                .padding(horizontal = 13.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Discover",
                                fontFamily = DinProFamily,
                                fontSize = 13.sp,
                                fontWeight = if (discoverSelected) FontWeight.Bold else FontWeight.Medium,
                                color = discoverTextColor
                            )
                        }

                        val playerSelected = skimTab == SkimTab.PLAYER
                        val playerBg by animateColorAsState(
                            targetValue = if (playerSelected) Color(0x3DFFFFFF) else Color.Transparent,
                            animationSpec = tween(180),
                            label = "PlayerTabBg"
                        )
                        val playerTextColor by animateColorAsState(
                            targetValue = if (playerSelected) Color.White else Color(0x88FFFFFF),
                            animationSpec = tween(180),
                            label = "PlayerTabText"
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(playerBg)
                                .clickable { skimViewModel.selectSkimTab(SkimTab.PLAYER) }
                                .padding(horizontal = 13.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Player",
                                fontFamily = DinProFamily,
                                fontSize = 13.sp,
                                fontWeight = if (playerSelected) FontWeight.Bold else FontWeight.Medium,
                                color = playerTextColor
                            )
                        }
                    }

                    // Right: Options Menu
                    IconButton(
                        onClick = { showMoreMenuSheet = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = Color(0xCCFFFFFF),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Full-Screen Aesthetic Lyrics Overlay
        AnimatedVisibility(
            visible = isFullscreenLyrics && currentTrack != null,
            enter = slideInVertically(
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                initialOffsetY = { it }
            ) + fadeIn(animationSpec = tween(250)),
            exit = slideOutVertically(
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                targetOffsetY = { it }
            ) + fadeOut(animationSpec = tween(200)),
            modifier = Modifier.fillMaxSize()
        ) {
            currentTrack?.let { track ->
                AestheticLyricsScreen(
                    track = track,
                    lyrics = lyrics,
                    isPlaying = isPlaying,
                    currentPositionMs = currentPositionMs,
                    totalDurationMs = totalDurationMs,
                    lyricsOffsetMs = lyricsOffsetMs,
                    onSeek = { pos -> skimViewModel.seekTo(pos) },
                    onTogglePlayPause = { triggerPlayPause() },
                    onPrevious = { skimViewModel.skipToPrevious() },
                    onNext = { skimViewModel.skipToNext() },
                    onClose = { isFullscreenLyrics = false },
                    onShareLyric = { showLyricShareDialog = true },
                    onAdjustLyricsOffset = { delta -> skimViewModel.adjustLyricsOffset(delta) },
                    onResetLyricsOffset = { skimViewModel.resetLyricsOffset() }
                )
            }
        }
    }

    // 1. Comments Bottom Sheet
    if (showCommentsSheet) {
        CommentBottomSheet(
            sheetState = commentSheetState,
            comments = comments,
            isLoading = isCommentsLoading,
            onDismissRequest = { showCommentsSheet = false }
        )
    }

    // 2. Queue / Up Next Bottom Sheet
    if (showQueueSheet) {
        val queueListState = rememberLazyListState()
        val grayscaleFilter = remember {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
        }
        LaunchedEffect(showQueueSheet) {
            if (tracks.isNotEmpty()) {
                queueListState.scrollToItem(currentIndex.coerceIn(0, tracks.lastIndex))
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = queueSheetState,
            containerColor = Color(0xFF141318),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f)
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Up Next",
                        fontFamily = DinProFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { skimViewModel.toggleTrueShuffle() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = "True Shuffle",
                                tint = if (isTrueShuffle) RessoAccent else Color(0xAAFFFFFF),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isTrueShuffle) "Shuffle ON" else "Shuffle",
                                fontFamily = DinProFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isTrueShuffle) RessoAccent else Color(0xAAFFFFFF)
                            )
                        }
                        TextButton(
                            onClick = { skimViewModel.refreshQueue() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Queue",
                                tint = RessoAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Refresh",
                                fontFamily = DinProFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RessoAccent
                            )
                        }
                        IconButton(onClick = { showQueueSheet = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    state = queueListState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tracks) { idx, track ->
                        val isCurrent = idx == currentIndex
                        val isPast = idx < currentIndex
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isCurrent -> RessoAccent.copy(alpha = 0.2f)
                                isPast -> Color(0xFF16151C)
                                else -> Color(0xFF1C1B24)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    skimViewModel.playTrackAt(idx)
                                    showQueueSheet = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (isPast) 0.50f else 1f)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = track.thumbnails?.lastOrNull()?.url,
                                    contentDescription = track.title,
                                    contentScale = ContentScale.Crop,
                                    colorFilter = if (isPast) grayscaleFilter else null,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        fontFamily = DinProFamily,
                                        fontSize = 14.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isCurrent) RessoAccent else Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = track.artists?.joinToString(", ") { it.name ?: "" } ?: "",
                                        fontFamily = DinProFamily,
                                        fontSize = 12.sp,
                                        color = Color(0x88FFFFFF),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isCurrent) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = RessoAccent,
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

    // 3. More Actions Bottom Sheet
    if (showMoreMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreMenuSheet = false },
            sheetState = moreMenuSheetState,
            containerColor = Color(0xFF141318),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = currentTrack?.title ?: "Options",
                    fontFamily = DinProFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Start Song Radio
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            currentTrack?.let { skimViewModel.playTrackAndStartRadio(it) }
                            showMoreMenuSheet = false
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Radio, null, tint = RessoAccent, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Start Song Radio", fontFamily = DinProFamily, fontSize = 15.sp, color = Color.White)
                }

                // Share Lyric Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showMoreMenuSheet = false
                            showLyricShareDialog = true
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.FormatQuote, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Share Lyric Quote Card", fontFamily = DinProFamily, fontSize = 15.sp, color = Color.White)
                }

                // Add to Playlist
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showMoreMenuSheet = false
                            showAddToPlaylistSheet = true
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.PlaylistAdd, null, tint = RessoAccent, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Add to Playlist", fontFamily = DinProFamily, fontSize = 15.sp, color = Color.White)
                }

                // Create Playlist
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showMoreMenuSheet = false
                            showCreatePlaylistDialog = true
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Create Playlist", fontFamily = DinProFamily, fontSize = 15.sp, color = Color.White)
                }

                // Sleep Timer (Full Feature Dialog with Custom Time)
                val sleepRemaining = sleepTimerState.timeRemaining
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showMoreMenuSheet = false
                            showSleepTimerSheet = true
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AvTimer, null, tint = RessoAccent, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = when {
                            sleepRemaining == -1 -> "Sleep Timer: End of song"
                            sleepRemaining > 0 -> "Sleep Timer: ${sleepRemaining}m remaining"
                            else -> "Sleep Timer"
                        },
                        fontFamily = DinProFamily,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }

                // 10-Band Graphic Equalizer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showMoreMenuSheet = false
                            showEqualizerSheet = true
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.GraphicEq, null, tint = RessoAccent, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Equalizer & Sound Effects", fontFamily = DinProFamily, fontSize = 15.sp, color = Color.White)
                        Text(
                            text = if (equalizerEnabled) "Active • $equalizerPreset" else "Bypassed (Flat)",
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            color = Color(0x88FFFFFF)
                        )
                    }
                }

                // Share URL
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            currentTrack?.let { track ->
                                val artist = track.artists?.firstOrNull()?.name ?: "Unknown Artist"
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Listening to \"${track.title}\" by $artist on Skim Music\nDownload Skim: https://github.com/Roixal/Kazatune/releases/tag/Stable"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Track"))
                            }
                            showMoreMenuSheet = false
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Share, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Share Track Link", fontFamily = DinProFamily, fontSize = 15.sp, color = Color.White)
                }

                // Play Next
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            currentTrack?.let { skimViewModel.playNext(it) }
                            showMoreMenuSheet = false
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PlaylistPlay, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Play Next", fontFamily = DinProFamily, fontSize = 15.sp, color = Color.White)
                }

                // Add to Queue
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            currentTrack?.let { skimViewModel.addToQueue(it) }
                            showMoreMenuSheet = false
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.QueueMusic, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Add to Queue", fontFamily = DinProFamily, fontSize = 15.sp, color = Color.White)
                }

                // Blacklist Track ("Don't play this song again")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showMoreMenuSheet = false
                            skimViewModel.blacklistCurrentTrack()
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Block, null, tint = RessoAccent, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Don't play this song again", fontFamily = DinProFamily, fontSize = 15.sp, color = RessoAccent)
                }

                // Blacklist Artist ("Don't recommend [Artist]")
                val mainArtist = currentTrack?.artists?.firstOrNull()?.name
                if (!mainArtist.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showMoreMenuSheet = false
                                skimViewModel.blacklistArtist(mainArtist)
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PersonOff, null, tint = Color(0xAAFFFFFF), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Don't recommend \"$mainArtist\"", fontFamily = DinProFamily, fontSize = 15.sp, color = Color(0xAAFFFFFF))
                    }
                }
            }
        }
    }

    // 4. Component 8: Lyric Quote Card Generator
    if (showLyricShareDialog && currentTrack != null) {
        LyricShareDialog(
            track = currentTrack,
            lyrics = lyrics,
            onDismissRequest = { showLyricShareDialog = false }
        )
    }

    // Sleep Timer Full Bottom Sheet
    if (showSleepTimerSheet) {
        val sleepRemaining = sleepTimerState.timeRemaining
        SleepTimerBottomSheet(
            timeRemainingMinutes = sleepRemaining,
            onSetTimer = { mins -> skimViewModel.setSleepTimer(mins) },
            onDismissRequest = { showSleepTimerSheet = false }
        )
    }

    // 10-Band Equalizer Bottom Sheet
    if (showEqualizerSheet) {
        EqualizerBottomSheet(
            enabled = equalizerEnabled,
            activePreset = equalizerPreset,
            bandsDb = equalizerBands,
            bassBoostStrength = equalizerBassBoost,
            onToggleEnabled = { settingsViewModel.setEqualizerEnabled(it) },
            onSelectPreset = { settingsViewModel.selectEqualizerPreset(it) },
            onBandChange = { idx, gain -> settingsViewModel.setEqualizerBand(idx, gain) },
            onBassBoostChange = { settingsViewModel.setBassBoost(it) },
            onDismissRequest = { showEqualizerSheet = false }
        )
    }

    // Add to Playlist Bottom Sheet
    if (showAddToPlaylistSheet && currentTrack != null) {
        AddToPlaylistBottomSheet(
            track = currentTrack,
            playlists = localPlaylists,
            onSelectPlaylist = { pl ->
                skimViewModel.addTrackToPlaylist(currentTrack, pl) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onCreateAndAdd = { name ->
                skimViewModel.createPlaylistAndAddTrack(name, currentTrack) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismissRequest = { showAddToPlaylistSheet = false }
        )
    }

    // Create Playlist Dialog
    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            onCreate = { name ->
                skimViewModel.createPlaylist(name) { pl ->
                    Toast.makeText(context, "Created playlist \"${pl.title}\"", Toast.LENGTH_SHORT).show()
                }
                Toast.makeText(context, "Created playlist \"$name\"", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun SkimPageCard(
    track: Track,
    isPlaying: Boolean,
    currentPositionMs: Long,
    totalDurationMs: Long,
    lyrics: Lyrics?,
    canvas: CanvasResult?,
    isLiked: Boolean,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    isFullscreenLyrics: Boolean,
    showDiscRefreshTip: Boolean = false,
    djTransitionProgress: Float? = null,
    outgoingArtworkUrl: String? = null,
    repeatState: RepeatState = RepeatState.None,
    onToggleRepeat: () -> Unit = {},
    onToggleLyricsFullscreen: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleDownload: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onHookClick: () -> Unit,
    onCommentsClick: () -> Unit,
    onQueueClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onReload: () -> Unit = {}
) {
    val artworkUrl = track.thumbnails?.lastOrNull()?.url
    val artistName = track.artists?.joinToString(", ") { it.name ?: "" } ?: ""
    val haptic = LocalHapticFeedback.current

    var doubleTapHeartOffset by remember { mutableStateOf<Offset?>(null) }

    // Calculate active synchronized lyric line
    val lines = lyrics?.lines ?: emptyList()
    val activeIndex = lines.indexOfLast { line ->
        val start = line.startTimeMs.toLongOrNull() ?: 0L
        currentPositionMs >= start
    }
    val currentLyricText = if (activeIndex >= 0) lines[activeIndex].words else null
    val nextLyricText = if (activeIndex >= 0 && activeIndex + 1 < lines.size) lines[activeIndex + 1].words else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(track.videoId) {
                detectTapGestures(
                    onTap = { onTogglePlayPause() },
                    onDoubleTap = { offset ->
                        doubleTapHeartOffset = offset
                        if (!isLiked) {
                            onToggleLike()
                        }
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )
            }
    ) {
        // Component 2: Background (Spotify Canvas Video Loop vs Downscaled 60fps Ambient Backdrop)
        val canvasUrl = canvas?.canvasUrl
        val isCanvasVideo = canvas?.isVideo == true && !canvasUrl.isNullOrBlank()
        val context = LocalContext.current
        val density = LocalDensity.current
        val configuration = LocalConfiguration.current
        val screenSize = remember(configuration, density) {
            ScreenSizeInfo(
                hDP = configuration.screenHeightDp,
                wDP = configuration.screenWidthDp,
                hPX = with(density) { configuration.screenHeightDp.dp.roundToPx() },
                wPX = with(density) { configuration.screenWidthDp.dp.roundToPx() }
            )
        }

        if (isCanvasVideo && isPlaying) {
            MediaPlayerView(
                context = context,
                density = density,
                url = canvasUrl!!,
                screenSize = screenSize,
                modifier = Modifier.fillMaxSize(),
                cropToBounds = true
            )
        } else {
            DynamicFluidMesh(
                seedString = track.videoId,
                artworkUrl = artworkUrl,
                orbAlpha = 0.65f
            )
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(artworkUrl)
                    .size(120, 120) // Downsample to 120x120 for 99% GPU blur speedup
                    .crossfade(true)
                    .build(),
                contentDescription = "Ambient Backdrop",
                contentScale = ContentScale.Crop,
                alpha = 0.25f,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(24.dp)
            )
        }

        // Dark Vignette Overlays
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x99000000),
                            Color(0x33000000),
                            Color(0x66000000),
                            Color(0xF5000000)
                        )
                    )
                )
        )

        val isDjMixing = com.kazatune.ui.theme.AppAccentState.djMixAnimationEnabled &&
            djTransitionProgress != null && !outgoingArtworkUrl.isNullOrBlank()
        val mixContentAlpha by animateFloatAsState(
            targetValue = if (isDjMixing) 0f else 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            label = "DjMixContentAlpha"
        )
        var lastMixOutgoingUrl by remember { mutableStateOf<String?>(null) }
        var lastMixProgress by remember { mutableFloatStateOf(0f) }
        if (isDjMixing) {
            lastMixOutgoingUrl = outgoingArtworkUrl
            lastMixProgress = djTransitionProgress ?: 0f
        }
        AnimatedVisibility(
            visible = isDjMixing,
            enter = fadeIn(animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)),
            exit = fadeOut(animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)),
            modifier = Modifier.fillMaxSize()
        ) {
            PaintMixArtworkTransition(
                outgoingArtworkUrl = lastMixOutgoingUrl,
                incomingArtworkUrl = artworkUrl,
                progress = lastMixProgress,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Main Content Column (fades out smoothly during DJ mixing, leaving only top & bottom bars)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = mixContentAlpha }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 96.dp, bottom = 84.dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // A. Top Synchronized Lyrics Banner (Clickable to expand fullscreen - Apple Liquid Glass)
            if (!isFullscreenLyrics) {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleLyricsFullscreen() },
                    shape = RoundedCornerShape(20.dp),
                    backgroundColor = Color(0x351E1C2C),
                    borderBrush = LiquidGlassColors.GlassBorderBrush
                ) {
                    AnimatedContent(
                        targetState = (currentLyricText ?: track.title) to (nextLyricText ?: artistName.ifBlank { "Skim Music" }),
                        transitionSpec = {
                            (fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                                slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it / 3 })
                                .togetherWith(
                                    fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                                        slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { -it / 3 }
                                )
                        },
                        label = "SmallLyricsBannerAnim"
                    ) { (primaryLine, secondaryLine) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = primaryLine,
                                fontFamily = DinProFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                minLines = 2,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 26.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = secondaryLine,
                                fontFamily = DinProFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0x99FFFFFF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // B. Center Content: Album Cover Card (latches small once 10s is reached on Canvas tracks)
            var hasPassed10Sec by remember(track.videoId) { mutableStateOf(false) }
            LaunchedEffect(currentPositionMs, isCanvasVideo, isPlaying) {
                if (isCanvasVideo && isPlaying && currentPositionMs >= 10_000L) {
                    hasPassed10Sec = true
                }
            }
            val showCompactArtForCanvas = isCanvasVideo && hasPassed10Sec
            val artWidthFraction by animateFloatAsState(
                targetValue = if (showCompactArtForCanvas) 0.36f else 0.92f,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                label = "CanvasArtWidth"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                contentAlignment = if (showCompactArtForCanvas) Alignment.BottomStart else Alignment.Center
            ) {
                // Center Album Cover Card
                Surface(
                    shape = RoundedCornerShape(if (showCompactArtForCanvas) 14.dp else 20.dp),
                    color = Color(0xFF1E1D24),
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth(artWidthFraction)
                        .aspectRatio(1f)
                ) {
                    AsyncImage(
                        model = artworkUrl,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // C. Song Title & Artist + Rotating Vinyl Disc
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            fontFamily = DinProFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = artistName.ifBlank { "Unknown Artist" },
                            fontFamily = DinProFamily,
                            fontSize = 14.sp,
                            color = Color(0xCCFFFFFF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val isWaitingToStart = !isPlaying && currentPositionMs == 0L
                        VinylDisc(
                            artworkUrl = artworkUrl,
                            isPlaying = isPlaying,
                            isBuffering = isWaitingToStart,
                            onClick = onReload,
                            modifier = Modifier.size(48.dp)
                        )
                        if (isWaitingToStart) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Tap disc",
                                fontFamily = DinProFamily,
                                fontSize = 10.sp,
                                color = Color(0x99FFFFFF)
                            )
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showDiscRefreshTip,
                    enter = fadeIn(tween(220)),
                    exit = fadeOut(tween(280)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(y = (-42).dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xEC16151E),
                        border = BorderStroke(1.dp, RessoAccent.copy(alpha = 0.6f)),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = RessoAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tap disc to refresh song on error",
                                fontFamily = DinProFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // D. Horizontal Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Actions: Like, Comment, Share, Hook
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Like Button
                    val heartColor by animateColorAsState(
                        targetValue = if (isLiked) RessoAccent else Color.White,
                        label = "HeartColor"
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleLike()
                        }
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = heartColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Like",
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }

                    // Comments Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onCommentsClick() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubble,
                            contentDescription = "Comments",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Chat",
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }

                    // Chorus / Hook Instant Jump Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onHookClick() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = "Jump to Chorus",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Chorus",
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }

                // Right Actions: Repeat, Download & Queue
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Repeat Button (Off -> Repeat Playlist -> Repeat Song -> Off)
                    IconButton(
                        onClick = onToggleRepeat,
                        modifier = Modifier.size(32.dp)
                    ) {
                        when (repeatState) {
                            RepeatState.One -> {
                                Icon(
                                    imageVector = Icons.Default.RepeatOne,
                                    contentDescription = "Repeat Song",
                                    tint = RessoAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            RepeatState.All -> {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = "Repeat Playlist",
                                    tint = RessoAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = "Repeat Off",
                                    tint = Color(0x66FFFFFF),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Download Button
                    IconButton(
                        onClick = onToggleDownload,
                        modifier = Modifier.size(32.dp)
                    ) {
                        when {
                            isDownloading -> {
                                CircularProgressIndicator(
                                    color = RessoAccent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            isDownloaded -> {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Downloaded",
                                    tint = RessoAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Download",
                                    tint = Color(0xCCFFFFFF),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Queue Button
                    IconButton(
                        onClick = onQueueClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = "Queue",
                            tint = Color(0xCCFFFFFF),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // E. Playback Controls & Working Audio Scrubber
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play / Pause Button with Toggle Scale Animation
                val playButtonScale by animateFloatAsState(
                    targetValue = if (isPlaying) 1f else 1.08f,
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                    label = "PlayScale"
                )

                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .size(42.dp)
                        .scale(playButtonScale)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Apple Music-style Scrubber & Live Time Indicator
                AppleMusicScrubber(
                    currentPositionMs = currentPositionMs,
                    totalDurationMs = totalDurationMs,
                    fallbackDurationSeconds = track.durationSeconds,
                    onSeek = onSeek,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Component 3: Double-Tap Bouncy Heart Burst Animation
        doubleTapHeartOffset?.let { offset ->
            DoubleTapHeartBurst(
                offset = offset,
                onDismiss = { doubleTapHeartOffset = null }
            )
        }
    }
}

// Component 3: TikTok-Style Double-Tap Heart Burst
@Composable
private fun DoubleTapHeartBurst(
    offset: Offset,
    onDismiss: () -> Unit
) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1.3f, spring(dampingRatio = 0.5f, stiffness = 600f))
        scale.animateTo(1.0f, tween(100))
        alpha.animateTo(0f, tween(250))
        onDismiss()
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(offset.x.roundToInt() - 40, offset.y.roundToInt() - 40) }
            .scale(scale.value)
    ) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = Color(0xFFFF0050).copy(alpha = alpha.value),
            modifier = Modifier.size(80.dp)
        )
    }
}

/**
 * Dedicated Landscape & Tablet Player:
 * Horizontal Apple Liquid Glass layout with Vinyl disc, audio scrubber, timing offset calibration,
 * and word-by-word synced scrolling lyrics.
 */
@Composable
fun SkimLandscapePlayer(
    track: Track,
    isPlaying: Boolean,
    currentPositionMs: Long,
    totalDurationMs: Long,
    lyrics: Lyrics?,
    isLiked: Boolean,
    lyricsOffsetMs: Long,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleLike: () -> Unit,
    onAdjustLyricsOffset: (Long) -> Unit,
    onResetLyricsOffset: () -> Unit,
    onSeek: (Long) -> Unit,
    onReload: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val artworkUrl = track.thumbnails?.lastOrNull()?.url
    val artistName = track.artists?.joinToString(", ") { it.name ?: "" } ?: ""

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // Dynamic Fluid Mesh Gradient + Ambient backdrop
        DynamicFluidMesh(
            seedString = track.videoId,
            artworkUrl = artworkUrl,
            orbAlpha = 0.60f
        )
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(artworkUrl)
                .size(140, 140)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.22f,
            modifier = Modifier.fillMaxSize().blur(28.dp)
        )

        // Dark gradient vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xEE0D0C13), Color(0xCC0D0C13), Color(0xF50D0C13))
                    )
                )
        )

        // Apple Music–Style Landscape / Docker Layout:
        // Open borderless left player (artwork + title + scrubber + transport) & large left-aligned lyrics on right
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 28.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT COLUMN (~38%): Large Album Art + Title/Artist + Scrubber + Transport
            Column(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1E1D24),
                    shadowElevation = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .aspectRatio(1f)
                        .clickable { onTogglePlayPause() }
                ) {
                    AsyncImage(
                        model = artworkUrl,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Title, Artist, Like & Sync offset
                Row(
                    modifier = Modifier.fillMaxWidth(0.86f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            fontFamily = DinProFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = artistName.ifBlank { "Unknown Artist" },
                            fontFamily = DinProFamily,
                            fontSize = 13.sp,
                            color = Color(0xAAFFFFFF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onToggleLike, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLiked) RessoAccent else Color(0xCCFFFFFF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Slim Apple Music-style Scrubber
                AppleMusicScrubber(
                    currentPositionMs = currentPositionMs,
                    totalDurationMs = totalDurationMs,
                    fallbackDurationSeconds = track.durationSeconds,
                    onSeek = onSeek,
                    modifier = Modifier.fillMaxWidth(0.86f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Clean Borderless Transport Controls
                Row(
                    modifier = Modifier.fillMaxWidth(0.76f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPrevious, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    IconButton(onClick = onNext, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.SkipNext, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
            }

            // RIGHT COLUMN (~62%): Large Left-Aligned Apple Music–Style Animated Lyrics
            Box(
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                SyncedLyricsOverlay(
                    lyrics = lyrics,
                    currentPositionMs = currentPositionMs + lyricsOffsetMs,
                    onLineClick = onSeek,
                    textAlign = TextAlign.Start,
                    activeFontSize = 27.sp,
                    inactiveFontSize = 22.sp,
                    contentPadding = PaddingValues(vertical = 100.dp),
                    scrollOffset = -180,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
