package voice.bookmark

import io.kotest.matchers.shouldBe
import org.junit.Test
import voice.common.constants.SORTING_BOOKMARK_LAST
import voice.common.constants.SORTING_BOOKMARK_NAME
import voice.common.constants.SORTING_BOOKMARK_TIME
import java.time.Instant

class BookmarkOrderTest {

  private val book = book("Book")
  private val early = book.bookmark(0, 1_000, "b", addedAt = Instant.ofEpochSecond(3))
  private val late = book.bookmark(1, 5_000, "a", addedAt = Instant.ofEpochSecond(1))
  private val newFirst = book.bookmark(0, 500, "c", addedAt = Instant.ofEpochSecond(10))
  private val newSecond = book.bookmark(0, 200, "d", addedAt = Instant.ofEpochSecond(20))
  private val all = listOf(newSecond, late, newFirst, early)
  private val newIds = listOf(newSecond.id, newFirst.id)

  @Test
  fun `new bookmarks go to the bottom, oldest first, in every order`() {
    orderBookmarks(all, book.chapters, SORTING_BOOKMARK_TIME, newIds) shouldBe listOf(early, late, newFirst, newSecond)
    orderBookmarks(all, book.chapters, SORTING_BOOKMARK_NAME, newIds) shouldBe listOf(late, early, newFirst, newSecond)
    orderBookmarks(all, book.chapters, SORTING_BOOKMARK_LAST, newIds) shouldBe listOf(early, late, newFirst, newSecond)
  }

  @Test
  fun `without new bookmarks the order is the chosen one`() {
    orderBookmarks(all, book.chapters, SORTING_BOOKMARK_TIME) shouldBe listOf(newSecond, newFirst, early, late)
    orderBookmarks(all, book.chapters, SORTING_BOOKMARK_LAST) shouldBe listOf(newSecond, newFirst, early, late)
  }

  @Test
  fun `untitled bookmarks are named after their chapter`() {
    defaultName(book.bookmark(1, 0), book.chapters) shouldBe "Part 2"
  }
}
