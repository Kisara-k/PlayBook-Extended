rootProject.name = "playbook"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
  repositories {
    gradlePluginPortal()
    mavenCentral()
    google()
  }
  includeBuild("plugins")
}

dependencyResolutionManagement {
  repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
  repositories {
    google()
    mavenCentral()
  }
}

// Keep in step with gradle/libs.versions.toml; the catalog is not available here.
plugins {
  id("org.jetbrains.kotlin.android") version "2.5.0" apply false
  id("com.android.application") version "9.5.3" apply false
  id("com.android.library") version "9.5.3" apply false
}

include(":app")
include(":strings")
include(":common")
include(":bookmark")
include(":data")
include(":playback")
include(":scanner")
include(":playbackScreen")
include(":sleepTimer")
include(":settings")
include(":search")
include(":cover")
include(":datastore")
include(":folderPicker")
include(":bookOverview")
include(":migration")
include(":pref")
include(":logging:core")
include(":logging:debug")
include(":documentfile")
include(":onboarding")
