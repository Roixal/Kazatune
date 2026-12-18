package com.kazatune.viewmodel

import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.domain.data.model.browse.artist.ResultSong
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.searchResult.songs.SongsResult

internal fun SongsResult.toTrack(): Track = Track(
    album = this.album,
    artists = this.artists,
    duration = this.duration,
    durationSeconds = this.durationSeconds,
    isAvailable = true,
    isExplicit = this.isExplicit ?: false,
    likeStatus = null,
    thumbnails = this.thumbnails,
    title = this.title ?: "Unknown",
    videoId = this.videoId,
    videoType = this.videoType,
    category = this.category,
    feedbackTokens = this.feedbackTokens,
    resultType = this.resultType
)

internal fun ResultSong.toTrack(): Track = Track(
    album = this.album,
    artists = this.artists,
    duration = null,
    durationSeconds = this.durationSeconds,
    isAvailable = this.isAvailable,
    isExplicit = this.isExplicit,
    likeStatus = this.likeStatus,
    thumbnails = this.thumbnails,
    title = this.title ?: "Unknown",
    videoId = this.videoId,
    videoType = this.videoType,
    category = null,
    feedbackTokens = null,
    resultType = null
)

internal fun Content.toTrack(): Track = Track(
    album = this.album,
    artists = this.artists,
    duration = null,
    durationSeconds = this.durationSeconds,
    isAvailable = true,
    isExplicit = this.isExplicit ?: false,
    likeStatus = null,
    thumbnails = this.thumbnails,
    title = this.title,
    videoId = this.videoId ?: "",
    videoType = this.videoType,
    category = null,
    feedbackTokens = null,
    resultType = null
)
