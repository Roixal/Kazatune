plugins {
    alias(libs.plugins.jetbrains.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvmToolchain(21)
}

configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "androidx.sqlite" && requested.name.startsWith("sqlite-bundled")) {
            useVersion("2.6.2")
            because("androidx.sqlite:sqlite-bundled:2.7.x dropped macOS x86_64 native binaries")
        }
    }
}

dependencies {
    implementation(projects.common)
    implementation(projects.data)
    implementation(projects.domain)
    implementation(projects.mediaJvm)

    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.jvm)
    implementation(libs.kotlinx.coroutinesSwing)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
}

compose.desktop {
    application {
        mainClass = "com.kazatune.desktop.MainKt"

        nativeDistributions {
            packageName = "Skim Music"
            packageVersion = "1.1.6"
            description = "Desktop music player"
            vendor = "Roixal"
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg,
            )
            val localMpvNatives = rootProject.layout.projectDirectory.dir("mpv-natives")
            if (localMpvNatives.asFile.isDirectory) {
                appResourcesRootDir.set(localMpvNatives)
            }
            macOS {
                bundleID = "com.roixal.skim"
                infoPlist {
                    extraKeysRawXml =
                        """
                        <key>NSCameraUsageDescription</key>
                        <string>Skim Music uses your camera for opt-in hand gesture playback and browsing controls.</string>
                        """.trimIndent()
                }
            }
        }
    }
}
