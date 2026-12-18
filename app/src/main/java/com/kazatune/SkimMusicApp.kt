package com.kazatune

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import com.aptabase.Aptabase
import com.kazatune.di.appModule
import com.maxrave.common.AppIdentity
import com.maxrave.data.di.loader.loadAllModules
import okio.Path.Companion.toOkioPath
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class SkimMusicApp : Application(), SingletonImageLoader.Factory {

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(100L * 1024 * 1024)
                    .build()
            }
            .build()

    override fun onCreate() {
        super.onCreate()
        com.kazatune.ui.theme.AppAccentState.init(this)

        // Privacy-friendly telemetry via Aptabase
        try {
            Aptabase.instance.initialize(this, "A-EU-6636938585")
            Aptabase.instance.trackEvent("app_started")
        } catch (_: Exception) {
            // Analytics should never crash the app
        }

        val identity = AppIdentity(
            applicationId = packageName,
            versionName = BuildConfig.VERSION_NAME,
            platform = "Android",
            isDevBuild = BuildConfig.DEBUG
        )

        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@SkimMusicApp)
            loadAllModules(identity)
            modules(appModule)
        }
    }
}
