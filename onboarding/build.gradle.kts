plugins {
  id("voice.library")
  id("voice.compose")
}

dependencies {
  implementation(projects.common)
  implementation(projects.strings)
  implementation(projects.data)
  implementation(projects.datastore)
  implementation(projects.folderPicker)
  implementation(projects.pref)

  implementation(libs.datastore)
  implementation(libs.coil)
}
