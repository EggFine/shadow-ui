pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id in setOf("com.android.application", "com.android.library")) {
                useModule("com.android.tools.build:gradle:9.5.2")
            }
        }
    }
    plugins {
        id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "shadow-ui"
