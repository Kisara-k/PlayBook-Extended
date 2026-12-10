plugins {
  id("voice.library")
  id("voice.compose")
}

dependencies {
  implementation(projects.common)
  implementation(projects.strings)
  implementation(projects.playback)
  implementation(projects.data)
  implementation(projects.sleepTimer)
  implementation(projects.scanner)
  implementation(projects.pref)
  implementation(libs.datastore)
}
