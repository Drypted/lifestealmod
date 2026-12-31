pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    // Multi-version orchestration.
    id("dev.kikugie.stonecutter") version "0.10.1"

    // Picks fabric-loom for 26.1+ and fabric-loom-remap for older versions.
    id("dev.kikugie.loom-back-compat") version "0.4.3"

    // Provisions the Java 17 / 21 / 25 toolchains required by each Minecraft version.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // Every stable release from 1.20 through the latest 26.x release.
        versions(
            "1.20", "1.20.1", "1.20.2", "1.20.3", "1.20.4", "1.20.5", "1.20.6",
            "1.21", "1.21.1", "1.21.2", "1.21.3", "1.21.4", "1.21.5",
            "1.21.6", "1.21.7", "1.21.8", "1.21.9", "1.21.10", "1.21.11",
            "26.1", "26.1.1", "26.1.2", "26.2", "26.3", "26.4", "26.4.1"
        )
        vcsVersion = "26.2"
    }
}

rootProject.name = "lifesteal"
