package com.maxrave.media3.cache

import java.io.File

internal const val DEFAULT_SONG_CACHE_MB = 512
internal const val DEFAULT_CANVAS_CACHE_MB = 128
internal val LEGACY_STREAM_CACHE_DIRS = listOf("exoplayer", "spotifyCanvas")
private const val STALE_UPDATE_GRACE_MS = 5 * 60 * 1000L

internal fun normalizeSongCacheLimitMb(rawLimitMb: Int): Int =
    if (rawLimitMb > 0) rawLimitMb else DEFAULT_SONG_CACHE_MB

internal fun directorySizeBytes(dir: File): Long {
    if (!dir.exists()) return 0L
    if (dir.isFile) return dir.length()
    return dir.walkBottomUp().filter { it.isFile }.sumOf { it.length() }
}

/**
 * Removes legacy unbounded stream/canvas caches from [filesDir] and stale installer APKs
 * from [cacheDir]/updates after an app upgrade.
 *
 * Intentionally never touches downloads (`filesDir/download`), Room databases, or DataStore prefs.
 */
internal fun cleanupLegacyUserCaches(
    filesDir: File,
    cacheDir: File,
    nowMs: Long = System.currentTimeMillis(),
    onDeleteLegacyMediaCache: (File) -> Unit = { dir -> dir.deleteRecursively() },
): Long {
    var reclaimedBytes = 0L

    for (name in LEGACY_STREAM_CACHE_DIRS) {
        val legacyDir = File(filesDir, name)
        if (!legacyDir.exists()) continue
        reclaimedBytes += directorySizeBytes(legacyDir)
        runCatching { onDeleteLegacyMediaCache(legacyDir) }
        if (legacyDir.exists()) {
            legacyDir.deleteRecursively()
        }
    }

    val updatesDir = File(cacheDir, "updates")
    if (updatesDir.isDirectory) {
        updatesDir.listFiles()?.forEach { file ->
            val isInstallerFile = file.name.endsWith(".apk") || file.name.endsWith(".download")
            val isStale = nowMs - file.lastModified() >= STALE_UPDATE_GRACE_MS
            if (isInstallerFile && isStale) {
                reclaimedBytes += directorySizeBytes(file)
                file.deleteRecursively()
            }
        }
    }

    return reclaimedBytes
}
