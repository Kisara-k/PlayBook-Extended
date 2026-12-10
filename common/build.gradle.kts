plugins {
  id("voice.library")
  id("voice.compose")
  id("org.jetbrains.kotlin.plugin.parcelize")
}

dependencies {
  implementation(projects.strings)
  implementation(projects.pref)

  implementation(libs.appCompat)
  implementation(libs.material)
  api(libs.immutable)
  api(libs.conductor)
  implementation(libs.serialization.json)
  implementation(files("libs/material-color-util.jar"))
}
