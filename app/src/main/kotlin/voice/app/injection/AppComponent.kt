package voice.app.injection

import android.app.Application
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory
import voice.app.AppController
import voice.app.features.MainActivity
import voice.app.features.bookOverview.EditCoverDialogController
import voice.app.features.widget.BaseWidgetProvider
import voice.app.uitools.SettingsContentObserver
import voice.common.AppScope

@SingleIn(AppScope::class)
@DependencyGraph(scope = AppScope::class)
interface AppComponent {

  fun inject(target: App)
  fun inject(target: BaseWidgetProvider)
  fun inject(target: AppController)
  fun inject(target: EditCoverDialogController)
  fun inject(target: MainActivity)
  fun inject(target: SettingsContentObserver)

  @DependencyGraph.Factory
  interface Factory {
    fun create(@Provides application: Application): AppComponent
  }

  companion object {
    fun factory(): Factory = createGraphFactory()
  }
}
