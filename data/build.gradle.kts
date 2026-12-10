plugins {
  id("voice.library")
  id("org.jetbrains.kotlin.plugin.parcelize")
  alias(libs.plugins.ksp)
}

ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

android {
  sourceSets {
    named("test") {
      assets.directories += "schemas"
    }
  }
}

dependencies {
  api(projects.common)
  api(projects.documentfile)
  implementation(projects.pref)

  implementation(libs.appCompat)
  implementation(libs.serialization.json)
  implementation(libs.datastore)
  implementation(libs.documentFile)

  api(libs.room.runtime)
  ksp(libs.room.compiler)

  testImplementation(libs.room.testing)
}
