package com.kazatune.ui.explore

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import com.kazatune.ui.component.SkimWaveLoader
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.kazatune.ui.theme.AppBackground
import com.kazatune.ui.theme.DinProFamily
import com.kazatune.ui.theme.LiquidGlassCard
import com.kazatune.ui.theme.LiquidGlassColors
import com.kazatune.ui.theme.LiquidGlassPill
import com.kazatune.ui.theme.RessoAccent
import com.kazatune.ui.theme.RessoOnAccent
import com.kazatune.viewmodel.ExploreCategory
import com.kazatune.viewmodel.SkimViewModel
import com.maxrave.domain.data.model.browse.album.Track

private enum class ExploreSectionMode {
    GENRES,
    MOODS
}

@Composable
fun ExploreView(
    skimViewModel: SkimViewModel,
    onPlayTrack: (Track) -> Unit,
    onPlayTracks: (List<Track>, Int) -> Unit = { tracks, idx -> onPlayTrack(tracks[idx]) },
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 190.dp
) {
    val categories by skimViewModel.exploreCategories.collectAsStateWithLifecycle()
    val selectedGenre by skimViewModel.selectedGenre.collectAsStateWithLifecycle()
    val activeMood by skimViewModel.activeMood.collectAsStateWithLifecycle()
    val moodTracks by skimViewModel.moodTracks.collectAsStateWithLifecycle()
    val isMoodLoading by skimViewModel.isMoodLoading.collectAsStateWithLifecycle()

    var sectionMode by remember { mutableStateOf(ExploreSectionMode.GENRES) }

    val genres = listOf("All", "Hip-Hop", "Pop", "Rock", "Electronic", "R&B", "Indie", "Dance", "Chill")
    val moods = listOf(
        "All" to "Trending tracks across your discovery feed",
        "Workout" to "High-tempo tracks to power training and cardio",
        "Chill" to "Laid-back tracks to relax and unwind",
        "Trending" to "Popular tracks climbing the charts right now",
        "Sad" to "Reflective tracks and emotional ballads",
        "Focus" to "Ambient, lo-fi, and deep work instrumentals",
        "Party" to "Dance and upbeat tracks for nights out",
        "Study" to "Calm instrumental soundscapes for studying",
        "Road Trip" to "Sing-along anthems for the open road",
        "Sleep" to "Gentle ambient tracks for quiet nights"
    )

    LaunchedEffect(Unit) {
        skimViewModel.ensureExploreLoaded()
    }

    LaunchedEffect(sectionMode) {
        if (sectionMode == ExploreSectionMode.MOODS && moodTracks.isEmpty()) {
            skimViewModel.loadMoodTracks(activeMood)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Explore Section Header + Genres / Moods Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Explore",
                fontFamily = DinProFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF1B1A23))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExploreSectionMode.entries.forEach { mode ->
                    val selected = sectionMode == mode
                    val bg by animateColorAsState(
                        targetValue = if (selected) Color(0x36FFFFFF) else Color.Transparent,
                        animationSpec = tween(160),
                        label = "ExploreModeBg"
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (selected) Color.White else Color(0x88FFFFFF),
                        animationSpec = tween(160),
                        label = "ExploreModeText"
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(15.dp))
                            .background(bg)
                            .clickable { sectionMode = mode }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (mode == ExploreSectionMode.GENRES) "Genres" else "Moods",
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor
                        )
                    }
                }
            }
        }

        if (sectionMode == ExploreSectionMode.GENRES) {
            // Genre Chips Header
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(genres) { genre ->
                    val isSelected = genre.equals(selectedGenre, ignoreCase = true)
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color(0xFF1B1A23),
                        animationSpec = tween(160),
                        label = "GenreChipBg"
                    )
                    val chipText by animateColorAsState(
                        targetValue = if (isSelected) Color.Black else Color(0xAAFFFFFF),
                        animationSpec = tween(160),
                        label = "GenreChipText"
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = chipBg,
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0x14FFFFFF)),
                        modifier = Modifier.clickable { skimViewModel.selectGenre(genre) }
                    ) {
                        Text(
                            text = genre,
                            fontFamily = DinProFamily,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = chipText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            if (categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = bottomContentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    SkimWaveLoader(label = "Loading explore")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = bottomContentPadding),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    items(categories) { category ->
                        ExploreShelfSection(
                            category = category,
                            onPlayTrack = onPlayTrack
                        )
                    }
                }
            }
        } else {
            // Moods & Vibes integrated directly inside Explore
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(moods) { (moodName, _) ->
                    val isSelected = moodName == activeMood
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color(0xFF1B1A23),
                        animationSpec = tween(160),
                        label = "MoodChipBg"
                    )
                    val chipText by animateColorAsState(
                        targetValue = if (isSelected) Color.Black else Color(0xCCFFFFFF),
                        animationSpec = tween(160),
                        label = "MoodChipText"
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = chipBg,
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0x14FFFFFF)),
                        modifier = Modifier.clickable { skimViewModel.selectMood(moodName) }
                    ) {
                        Text(
                            text = moodName,
                            fontFamily = DinProFamily,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = chipText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            val currentDesc = moods.find { it.first == activeMood }?.second ?: "Handpicked mood collection"
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                shape = RoundedCornerShape(18.dp),
                backgroundColor = LiquidGlassColors.GlassSurfaceDark,
                borderBrush = LiquidGlassColors.GlassBorderBrush
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeMood,
                            fontFamily = DinProFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = currentDesc,
                            fontFamily = DinProFamily,
                            fontSize = 12.sp,
                            color = Color(0xAAFFFFFF),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    if (moodTracks.isNotEmpty()) {
                        LiquidGlassPill(
                            onClick = { onPlayTracks(moodTracks, 0) },
                            backgroundColor = Color.White,
                            borderBrush = LiquidGlassColors.GlassBorderSubtleBrush
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlayArrow, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play All", fontFamily = DinProFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                isMoodLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(bottom = bottomContentPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        SkimWaveLoader(label = "Loading mood")
                    }
                }
                moodTracks.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(bottom = bottomContentPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No songs found for this mood.",
                            fontFamily = DinProFamily,
                            fontSize = 14.sp,
                            color = Color(0x88FFFFFF)
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = bottomContentPadding
                        )
                    ) {
                        itemsIndexed(moodTracks) { index, track ->
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPlayTracks(moodTracks, index) },
                                shape = RoundedCornerShape(14.dp),
                                backgroundColor = Color(0x221F1E28),
                                borderBrush = LiquidGlassColors.GlassBorderBrush,
                                borderWidth = 0.5.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val thumb = track.thumbnails?.lastOrNull()?.url
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF2C2B33)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!thumb.isNullOrBlank()) {
                                            AsyncImage(
                                                model = thumb,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(50.dp)
                                            )
                                        } else {
                                            Icon(Icons.Default.MusicNote, null, tint = RessoAccent, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.title,
                                            fontFamily = DinProFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = track.artists?.joinToString(", ") { it.name ?: "" } ?: "Unknown Artist",
                                            fontFamily = DinProFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xAAFFFFFF),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = RessoAccent,
                                        modifier = Modifier.size(22.dp)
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

@Composable
private fun ExploreShelfSection(
    category: ExploreCategory,
    onPlayTrack: (Track) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = category.title,
            fontFamily = DinProFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(category.tracks) { track ->
                ExploreTrackCard(track = track, onClick = { onPlayTrack(track) })
            }
        }
    }
}

@Composable
private fun ExploreTrackCard(
    track: Track,
    onClick: () -> Unit
) {
    val artworkUrl = track.thumbnails?.lastOrNull()?.url
    val artistName = track.artists?.joinToString(", ") { it.name ?: "" } ?: ""

    Column(
        modifier = Modifier
            .width(136.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(136.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF1E1D26))
        ) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = track.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(28.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xCC000000)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = track.title,
            fontFamily = DinProFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = artistName.ifBlank { "Unknown Artist" },
            fontFamily = DinProFamily,
            fontSize = 11.sp,
            color = Color(0x88FFFFFF),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
