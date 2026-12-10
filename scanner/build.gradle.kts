plugins {
  id("voice.library")
}

dependencies {
  implementation(projects.data)
  implementation(projects.common)
  implementation(projects.pref)

  implementation(libs.serialization.json)
  implementation(libs.documentFile)
  implementation(libs.datastore)

  implementation(libs.media3.exoplayer)
  implementation(libs.media3.inspector)
  implementation(libs.coroutines.guava)
  implementation(libs.jebml)
  implementation(libs.slf4j.nop)
}
