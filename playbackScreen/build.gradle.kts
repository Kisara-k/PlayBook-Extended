plugins {
  id("voice.library")
  id("voice.compose")
}

dependencies {
  implementation(projects.common)
  implementation(projects.strings)
  implementation(projects.playback)
  implementation(projects.data)
  implementation(projects.datastore)
  implementation(projects.sleepTimer)
  implementation(projects.pref)

  implementation(libs.datastore)
  implementation(libs.coil)
  implementation(libs.material)
  implementation(libs.media3.session)
}
