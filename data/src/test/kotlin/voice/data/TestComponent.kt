package voice.data

import androidx.room.migration.Migration
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraph
import voice.common.AppScope
import voice.common.compose.SharedComponent

@SingleIn(AppScope::class)
@DependencyGraph(scope = AppScope::class, excludes = [SharedComponent::class])
interface TestComponent {

  val migrations: Set<@JvmSuppressWildcards Migration>
}

internal fun allMigrations(): Array<Migration> = createGraph<TestComponent>().migrations.toTypedArray()
