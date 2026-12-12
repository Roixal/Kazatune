package com.kazatune.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.maxrave.common.AppIdentity
import com.maxrave.data.di.loader.loadAllModules
import org.koin.core.context.startKoin

fun main() {
    startKoin {}
    loadAllModules(
        AppIdentity(
            applicationId = "com.roixal.skim",
            versionName = "1.1.6",
            platform = "Desktop",
            isDevBuild = true,
        ),
    )

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Skim Music",
        ) {
            DesktopApp()
        }
    }
}
