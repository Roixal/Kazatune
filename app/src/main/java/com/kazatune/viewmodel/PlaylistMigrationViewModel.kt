package com.kazatune.viewmodel

import androidx.lifecycle.ViewModel
import com.kazatune.migration.MigrationState
import com.kazatune.migration.PlaylistMigrationManager
import kotlinx.coroutines.flow.StateFlow

/**
 * Thin ViewModel delegating playlist migration to [PlaylistMigrationManager]
 * so conversions keep running in the background across screen/dialog dismissals.
 */
class PlaylistMigrationViewModel(
    private val migrationManager: PlaylistMigrationManager
) : ViewModel() {

    val migrationState: StateFlow<MigrationState> = migrationManager.migrationState

    fun resetState() = migrationManager.resetState()

    fun cancelMigration() = migrationManager.cancelMigration()

    fun migratePlaylist(name: String, rawInput: String) =
        migrationManager.startMigration(name, rawInput)

    internal companion object {
        internal fun extractTrustedSpotifyUrl(rawInput: String): String? =
            PlaylistMigrationManager.extractTrustedSpotifyUrl(rawInput)

        internal fun scoreCandidate(
            candidate: com.maxrave.domain.data.model.searchResult.songs.SongsResult,
            target: PlaylistMigrationManager.TrackQuery
        ): Int = PlaylistMigrationManager.scoreCandidate(candidate, target)
    }
}
