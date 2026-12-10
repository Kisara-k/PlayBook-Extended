import com.android.build.api.dsl.ApplicationDefaultConfig
import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/** Android, Kotlin and dependency-injection setup shared by every module. */
fun Project.baseSetup() {
  val libs = extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
  fun version(name: String): String = libs.findVersion(name).get().requiredVersion

  pluginManager.apply("dev.zacsweers.metro")
  pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

  val bytecode = version("jvm-bytecode")
  tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
      jvmTarget.set(JvmTarget.fromTarget(bytecode))
      optIn.addAll(
        "kotlin.RequiresOptIn",
        "kotlin.ExperimentalStdlibApi",
        "kotlin.contracts.ExperimentalContracts",
        "kotlin.time.ExperimentalTime",
        "kotlinx.coroutines.ExperimentalCoroutinesApi",
        "kotlinx.coroutines.FlowPreview",
      )
    }
  }
  tasks.withType<Test>().configureEach {
    // not every module has tests
    failOnNoDiscoveredTests.set(false)
  }
  extensions.configure<KotlinProjectExtension> {
    jvmToolchain {
      languageVersion.set(JavaLanguageVersion.of(version("jvm-toolchain").toInt()))
    }
  }
  configureRobolectricSdk(this)
  val lintFile = layout.settingsDirectory.file("lint.xml").asFile
  extensions.configure<CommonExtension> {
    namespace = "voice." + path.removePrefix(":").replace(':', '.')
    compileOptions.apply {
      sourceCompatibility = JavaVersion.toVersion(bytecode)
      targetCompatibility = JavaVersion.toVersion(bytecode)
    }
    defaultConfig.apply {
      if (this is ApplicationDefaultConfig) {
        targetSdk = version("sdk-target").toInt()
      }
      minSdk = version("sdk-min").toInt()
    }
    val compileVersion = version("sdk-compile").split(".")
    compileSdk {
      version = release(compileVersion[0].toInt()) {
        minorApiLevel = compileVersion.getOrNull(1)?.toInt()
      }
    }
    testOptions.apply {
      unitTests.isReturnDefaultValues = true
      unitTests.isIncludeAndroidResources = true
    }
    lint.lintConfig = lintFile
  }
  dependencies.run {
    add("implementation", platform(libs.findLibrary("compose-bom").get()))
    add("implementation", libs.findLibrary("coroutines.core").get())
    add("implementation", libs.findLibrary("coroutines.android").get())
    add("implementation", libs.findLibrary("androidxCore").get())
    if (path != ":logging:core") {
      add("implementation", project(":logging:core"))
    }
    add("testImplementation", libs.findBundle("testing-jvm").get())
  }
}
