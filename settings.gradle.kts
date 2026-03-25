import org.gradle.internal.management.VersionCatalogBuilderInternal
import org.gradle.util.internal.VersionNumber.version

rootProject.name = "rrr"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        maven("https://packages.jetbrains.team/maven/p/mpp/dev")
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://packages.jetbrains.team/maven/p/mpp/dev")
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
//    versionCatalogs {
//        create("libs") {
//            from(files("modules/radioplayer/gradle/libs.versions.toml"))
//        }
//    }
}

include(":composeApp")
include(":shared")
include(":modules:radioplayer:radioplayer")
include(":modules:expandable-player:expandable")
