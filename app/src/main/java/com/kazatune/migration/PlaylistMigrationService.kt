package com.kazatune.migration

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.kazatune.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/**
 * Foreground service keeping playlist migration running in the background with
 * a live progress notification and Cancel action button.
 */
class PlaylistMigrationService : Service() {

    private val migrationManager: PlaylistMigrationManager by inject()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var stateJob: Job? = null

    private val notificationManager by lazy {
        getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            migrationManager.cancelMigration()
            stopForegroundAndSelf()
            return START_NOT_STICKY
        }

        val initialState = migrationManager.migrationState.value as? MigrationState.Processing
            ?: MigrationState.Processing("Playlist Import", "Preparing import...", 0, 0)
        val initialNotification = buildProgressNotification(initialState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                initialNotification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, initialNotification)
        }

        if (stateJob == null) {
            stateJob = serviceScope.launch {
                migrationManager.migrationState.collect { state ->
                    when (state) {
                        is MigrationState.Processing -> {
                            notificationManager.notify(NOTIFICATION_ID, buildProgressNotification(state))
                        }
                        is MigrationState.Success -> {
                            stopForegroundAndSelf()
                            notifyFinal(
                                title = "Playlist Imported",
                                text = "\"${state.playlistTitle}\" (${state.songCount} tracks)"
                            )
                        }
                        is MigrationState.Error -> {
                            stopForegroundAndSelf()
                            notifyFinal(
                                title = "Playlist Import Failed",
                                text = state.message
                            )
                        }
                        is MigrationState.Cancelled, MigrationState.Idle -> {
                            stopForegroundAndSelf()
                        }
                    }
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun stopForegroundAndSelf() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stateJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Playlist Import",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background playlist conversion progress"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun openAppPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelPendingIntent(): PendingIntent {
        val cancelIntent = Intent(this, PlaylistMigrationService::class.java).apply {
            action = ACTION_CANCEL
        }
        return PendingIntent.getService(
            this,
            CANCEL_REQUEST_CODE,
            cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildProgressNotification(state: MigrationState.Processing): Notification {
        val countLabel = if (state.total > 0) " (${state.current}/${state.total})" else ""
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("${state.playlistName}$countLabel")
            .setContentText(state.progress)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setProgress(state.total.coerceAtLeast(1), state.current.coerceAtLeast(0), state.total <= 0)
            .setContentIntent(openAppPendingIntent())
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Cancel",
                cancelPendingIntent()
            )
            .build()
    }

    private fun notifyFinal(title: String, text: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent())
            .build()
        notificationManager.notify(RESULT_NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "skimmusic_migration_channel"
        const val NOTIFICATION_ID = 8901
        private const val RESULT_NOTIFICATION_ID = 8902
        private const val CANCEL_REQUEST_CODE = 8903
        const val ACTION_CANCEL = "com.kazatune.action.CANCEL_MIGRATION"

        fun start(context: Context) {
            val intent = Intent(context, PlaylistMigrationService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
