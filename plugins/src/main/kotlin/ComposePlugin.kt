import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/** Apply after voice.app or voice.library. */
class ComposePlugin : Plugin<Project> {

  override fun apply(target: Project) {
    val libs = target.extensions.getByType(VersionCatalogsExtension::class.java).named("libs")
    target.pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    target.extensions.configure<CommonExtension> {
      buildFeatures.compose = true
    }
    target.dependencies.add("implementation", libs.findBundle("compose").get())
    target.dependencies.add("debugImplementation", libs.findLibrary("compose-ui-tooling").get())
    target.tasks.withType<KotlinCompile>().configureEach {
      compilerOptions.optIn.addAll(
        "androidx.compose.animation.graphics.ExperimentalAnimationGraphicsApi",
        "androidx.compose.material3.ExperimentalMaterial3Api",
        "androidx.compose.foundation.ExperimentalFoundationApi",
        "androidx.compose.ui.ExperimentalComposeUiApi",
        "androidx.compose.animation.ExperimentalAnimationApi",
        "androidx.compose.foundation.layout.ExperimentalLayoutApi",
      )
    }
  }
}
