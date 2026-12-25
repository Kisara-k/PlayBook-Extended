plugins {
  id("voice.library")
  id("voice.compose")
}

dependencies {
  implementation(projects.common)
  implementation(projects.strings)
  implementation(projects.data)
  implementation(projects.pref)
  implementation(libs.datastore)
  implementation(libs.coroutines.guava)
  implementation(libs.serialization.json)
  implementation(libs.coil)

  implementation(libs.media3.exoplayer)
  implementation(libs.media3.session)
  testImplementation(libs.media3.testUtils.core)
  testImplementation(libs.media3.testUtils.robolectric)
  testImplementation(libs.media3.testUtils.core)
  testImplementation(libs.media3.testUtils.robolectric)
}
