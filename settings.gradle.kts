pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    // Versions live here so a plugin is fetched only by the module that applies it.
    plugins {
        id("com.android.application") version "8.9.1"
        id("org.jetbrains.kotlin.android") version "2.0.21"
        id("org.jetbrains.kotlin.jvm") version "2.0.21"
        id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
        id("io.github.takahirom.roborazzi") version "1.39.0"
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MahjongClassic"

include(":engine")
// `-PengineOnly=true` skips the Android app, so the rules can be tested on a machine without the Android SDK.
if (providers.gradleProperty("engineOnly").orNull != "true") {
    include(":app")
}
