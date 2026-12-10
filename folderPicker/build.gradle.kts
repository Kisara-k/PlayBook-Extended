plugins {
  id("voice.library")
  id("voice.compose")
}

dependencies {
  testImplementation(libs.molecule)
  implementation(projects.common)
  implementation(projects.strings)
  implementation(projects.playback)
  implementation(projects.data)
  implementation(projects.sleepTimer)
  implementation(projects.documentfile)
  implementation(projects.pref)

  implementation(libs.datastore)
  implementation(libs.coil)
  implementation(libs.documentFile)
}
