package voice.data.repo

import io.kotest.matchers.shouldBe
import org.junit.Test
import voice.common.BookId
import voice.data.Bookmark
import voice.data.ChapterId
import java.time.Instant

class NewBookmarksTest {

  private fun bookmark(book: String) = Bookmark(
    bookId = BookId(book),
    chapterId = ChapterId("c"),
    title = null,
    time = 0,
    addedAt = Instant.EPOCH,
    setBySleepTimer = false,
    id = Bookmark.Id.random(),
  )

  @Test
  fun `take returns a book's new bookmarks once`() {
    val newBookmarks = NewBookmarks()
    val a1 = bookmark("a")
    val a2 = bookmark("a")
    val b = bookmark("b")
    listOf(a1, a2, b).forEach(newBookmarks::add)

    newBookmarks.take(BookId("a")) shouldBe setOf(a1.id, a2.id)
    newBookmarks.take(BookId("a")) shouldBe emptySet()
    newBookmarks.take(BookId("b")) shouldBe setOf(b.id)
  }

  @Test
  fun `remove forgets an undone bookmark`() {
    val newBookmarks = NewBookmarks()
    val a1 = bookmark("a")
    val a2 = bookmark("a")
    listOf(a1, a2).forEach(newBookmarks::add)
    newBookmarks.remove(a1)

    newBookmarks.take(BookId("a")) shouldBe setOf(a2.id)
  }
}
