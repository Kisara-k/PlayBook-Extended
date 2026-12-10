package voice.data.repo.internals.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.binding
import voice.common.AppScope
import dev.zacsweers.metro.Inject

@ContributesIntoSet(AppScope::class, binding = binding<Migration>())
class Migration51
@Inject constructor() : IncrementalMigration(51) {

  override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE bookSettings ADD showChapterNumbers INTEGER NOT NULL DEFAULT 1")
  }
}
