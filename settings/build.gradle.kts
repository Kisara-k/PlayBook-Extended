plugins {
  id("voice.library")
  id("voice.compose")
}

dependencies {
  implementation(projects.bookmark)
  implementation(projects.common)
  implementation(projects.strings)
  implementation(projects.playback)
  implementation(projects.data)
  implementation(projects.pref)
  implementation(libs.material)

  implementation(libs.colorpicker)

  //PlayBook
  implementation(projects.scanner)
}
