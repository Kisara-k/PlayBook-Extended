package voice.data.repo

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import voice.data.ADD_DUPLICATE_WINDOW_MS
import voice.data.book
import voice.data.repo.internals.AppDb

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class BookmarkRepoTest {

  private val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDb::class.java)
    .allowMainThreadQueries()
    .build()
  private val repo = BookmarkRepo(db.bookmarkDao(), db)

  @After
  fun closeDb() = db.close()

  @Test
  fun addingAtTheSamePositionReturnsTheExistingBookmark() = runTest {
    val book = book(time = 4_600)
    val first = repo.addBookmarkAtBookPosition(book, title = null, setBySleepTimer = false)
    val again = repo.addBookmarkAtBookPosition(book, title = null, setBySleepTimer = false)
    val withinWindow = repo.addBookmarkAtBookPosition(
      book.copy(content = book.content.copy(positionInChapter = 4_600 + ADD_DUPLICATE_WINDOW_MS)),
      title = null,
      setBySleepTimer = false,
    )

    first.added shouldBe true
    again shouldBe first.copy(added = false)
    withinWindow shouldBe first.copy(added = false)
    repo.bookmarks(book.content).size shouldBe 1
  }

  @Test
  fun aMomentLaterAddsAnotherBookmark() = runTest {
    val book = book(time = 4_600)
    repo.addBookmarkAtBookPosition(book, title = null, setBySleepTimer = false)
    val later = repo.addBookmarkAtBookPosition(
      book.copy(content = book.content.copy(positionInChapter = 4_600 + ADD_DUPLICATE_WINDOW_MS + 1)),
      title = null,
      setBySleepTimer = false,
    )

    later.added shouldBe true
    repo.bookmarks(book.content).size shouldBe 2
  }
}
