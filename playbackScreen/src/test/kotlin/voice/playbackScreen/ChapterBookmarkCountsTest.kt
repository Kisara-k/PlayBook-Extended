package voice.playbackScreen

import io.kotest.matchers.shouldBe
import org.junit.Test
import voice.common.BookId
import voice.data.Bookmark
import voice.data.Chapter
import voice.data.ChapterId
import voice.data.MarkData
import java.time.Instant

class ChapterBookmarkCountsTest {

  private val bookId = BookId("http://book")

  // one file with three marks, then a file without marks
  private val first = chapter("http://1", duration = 300_000, marks = listOf(0L, 100_000L, 200_000L))
  private val second = chapter("http://2", duration = 60_000, marks = emptyList())

  @Test
  fun countsBookmarksPerMarkInListOrder() {
    val bookmarks = listOf(
      bookmark(first, 5_000),
      bookmark(first, 150_000),
      bookmark(first, 199_999),
      bookmark(second, 30_000),
    )
    bookmarkCountsPerMark(listOf(first, second), bookmarks) shouldBe listOf(1, 2, 0, 1)
  }

  @Test
  fun bookmarksOfOtherChaptersAreIgnored() {
    val other = chapter("http://other", duration = 1_000, marks = emptyList())
    bookmarkCountsPerMark(listOf(first, second), listOf(bookmark(other, 10))) shouldBe listOf(0, 0, 0, 0)
  }

  @Test
  fun aBookmarkPastTheLastMarkCountsForIt() {
    bookmarkCountsPerMark(listOf(second), listOf(bookmark(second, 70_000))) shouldBe listOf(1)
  }

  private fun chapter(id: String, duration: Long, marks: List<Long>) = Chapter(
    id = ChapterId(id),
    name = id,
    duration = duration,
    fileLastModified = Instant.EPOCH,
    markData = marks.mapIndexed { index, start -> MarkData(start, "mark $index") },
    cover = null,
  )

  private fun bookmark(chapter: Chapter, time: Long) = Bookmark(
    bookId = bookId,
    chapterId = chapter.id,
    title = null,
    time = time,
    addedAt = Instant.EPOCH,
    setBySleepTimer = false,
    id = Bookmark.Id.random(),
  )
}
