package voice.app.injection

import android.app.Application
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory
import voice.app.features.MainActivity
import voice.app.scanner.CoverSaver
import voice.app.features.widget.BaseWidgetProvider
import voice.app.uitools.SettingsContentObserver
import voice.common.AppScope
import voice.data.repo.BookContentRepo
import voice.data.repo.ChapterRepo

@SingleIn(AppScope::class)
@DependencyGraph(scope = AppScope::class)
interface AppComponent {

  val coverSaver: CoverSaver
  val bookContentRepo: BookContentRepo
  val chapterRepo: ChapterRepo

  fun inject(target: App)
  fun inject(target: BaseWidgetProvider)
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
