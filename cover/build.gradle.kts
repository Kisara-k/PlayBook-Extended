plugins {
  id("voice.library")
  id("voice.compose")
}

dependencies {
  implementation(projects.data)
  implementation(projects.strings)
  implementation(projects.pref)

  implementation(libs.bundles.retrofit)
  implementation(libs.okhttp)
  implementation(libs.coil.network)
  implementation(libs.paging.compose)
  implementation(libs.paging.runtime)

  implementation(libs.serialization.json)
}
