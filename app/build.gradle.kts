plugins {
  id("voice.app")
  id("voice.compose")
  id("org.jetbrains.kotlin.plugin.parcelize")
}

android {
  androidResources {
    generateLocaleConfig = true
  }

  defaultConfig {
    // An own id, so this build installs beside the Play Store app instead of conflicting with it.
    applicationId = "local.playbook.full"
    versionCode = libs.versions.versionCode.get().toInt()
    versionName = libs.versions.versionName.get()
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      // Personal build: the local debug key is enough to install it.
      signingConfig = signingConfigs.getByName("debug")
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard.pro")
    }
    debug {
      applicationIdSuffix = ".debug"
    }
  }

  buildFeatures {
    buildConfig = true
    resValues = true
  }
}

dependencies {
  implementation(projects.strings)
  implementation(projects.datastore)
  implementation(projects.common)
  implementation(projects.data)
  implementation(projects.playback)
  implementation(projects.scanner)
  implementation(projects.playbackScreen)
  implementation(projects.sleepTimer)
  implementation(projects.settings)
  implementation(projects.folderPicker)
  implementation(projects.bookOverview)
  implementation(projects.migration)
  implementation(projects.search)
  implementation(projects.cover)
  implementation(projects.documentfile)
  implementation(projects.onboarding)
  implementation(projects.bookmark)
  implementation(projects.pref)

  implementation(libs.appCompat)
  implementation(libs.material)
  implementation(libs.datastore)
  implementation(libs.serialization.json)
  implementation(libs.coil)
  implementation(libs.media3.exoplayer)
  implementation(libs.media3.session)
  implementation(libs.navigation3.ui)
  implementation(libs.lifecycle.viewmodel.navigation3)

  debugImplementation(projects.logging.debug)

  testImplementation(libs.compose.ui.test)
}
